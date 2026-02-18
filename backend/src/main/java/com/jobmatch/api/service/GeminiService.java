package com.jobmatch.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobmatch.api.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Serviço compartilhado para chamadas à API do Gemini.
 * Centraliza o HTTP client, tratamento de erros e parsing da resposta.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=";

    private final ObjectMapper objectMapper;
    private final GeminiRateLimiterService rateLimiter;

    /**
     * Envia um prompt para o Gemini e retorna o texto gerado.
     * Já consome uma cota do rate limiter.
     *
     * @param prompt  Texto completo do prompt
     * @return Texto da resposta do Gemini (já limpo de markdown se houver)
     */
    public String generate(String prompt) {
        rateLimiter.checkAndIncrement();
        return callGemini(prompt);
    }

    /**
     * Envia um prompt e retorna a resposta como JsonNode já parseado.
     * Útil quando a resposta esperada é JSON estruturado.
     */
    public JsonNode generateJson(String prompt) {
        String rawText = generate(prompt);
        String cleanedJson = cleanJson(rawText);
        try {
            return objectMapper.readTree(cleanedJson);
        } catch (Exception e) {
            log.error("Erro ao parsear JSON do Gemini: {}\nTexto recebido: {}", e.getMessage(), cleanedJson);
            throw new BusinessException("Não foi possível interpretar a resposta da IA. Tente novamente.");
        }
    }

    // -------------------------------------------------------------------------
    // Privado
    // -------------------------------------------------------------------------

    private String callGemini(String prompt) {
        try {
            String escapedPrompt = objectMapper.writeValueAsString(prompt);
            // Remove aspas externas que o ObjectMapper adiciona
            escapedPrompt = escapedPrompt.substring(1, escapedPrompt.length() - 1);

            String requestBody = """
                    {
                      "contents": [{
                        "parts": [{"text": "%s"}]
                      }],
                      "generationConfig": {
                        "temperature": 0.2,
                        "maxOutputTokens": 4096
                      }
                    }
                    """.formatted(escapedPrompt);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_URL + geminiApiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(90))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 429) {
                log.warn("Gemini retornou 429 (rate limit). Body: {}", response.body());
                throw new BusinessException("Limite de requisições por minuto atingido. Aguarde alguns segundos e tente novamente.");
            }

            if (response.statusCode() != 200) {
                log.error("Gemini retornou status {}: {}", response.statusCode(), response.body());
                throw new BusinessException("Serviço de IA indisponível. Tente novamente em instantes.");
            }

            JsonNode root = objectMapper.readTree(response.body());
            String generatedText = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText();

            log.debug("Gemini respondeu com {} caracteres", generatedText.length());
            return generatedText;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao chamar Gemini API: {}", e.getMessage());
            throw new BusinessException("Erro ao comunicar com a IA: " + e.getMessage());
        }
    }

    private String cleanJson(String text) {
        if (text == null) return "{}";
        text = text.trim();
        if (text.startsWith("```")) {
            text = text.replaceAll("^```[a-z]*\\n?", "").replaceAll("```$", "").trim();
        }
        return text;
    }
}