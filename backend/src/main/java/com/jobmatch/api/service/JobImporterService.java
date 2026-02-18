package com.jobmatch.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobmatch.api.dto.ImportedJobDTO;
import com.jobmatch.api.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Importa dados de uma vaga a partir de uma URL.
 *
 * Fluxo:
 *  1. Faz o download do HTML da URL via Jsoup
 *  2. Extrai o texto limpo da página (remove scripts, estilos, nav, footer)
 *  3. Envia para o Gemini para extrair os dados estruturados da vaga
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobImporterService {

    private final GeminiService geminiService;

    public ImportedJobDTO importFromUrl(String url) {
        log.info("Importando vaga da URL: {}", url);

        // 1. Faz o download e extrai texto limpo
        String pageText = fetchPageText(url);

        if (pageText.isBlank()) {
            throw new BusinessException("Não foi possível extrair conteúdo da página. " +
                    "O site pode exigir autenticação ou usar JavaScript para carregar o conteúdo.");
        }

        if (pageText.length() < 200) {
            throw new BusinessException("Conteúdo da página muito curto para extrair dados da vaga. " +
                    "Tente copiar e colar a descrição manualmente.");
        }

        // 2. Envia para o Gemini
        String prompt = buildPrompt(pageText, url);
        JsonNode result = geminiService.generateJson(prompt);

        return parseResult(result, url);
    }

    // -------------------------------------------------------------------------
    // Busca e limpeza do HTML
    // -------------------------------------------------------------------------

    private String fetchPageText(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                            "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .referrer("https://www.google.com")
                    .timeout(15_000)
                    .get();

            // Remove elementos irrelevantes para economizar tokens
            doc.select("script, style, nav, header, footer, iframe, " +
                    "[class*='cookie'], [class*='banner'], [class*='popup'], " +
                    "[class*='ad-'], [id*='ad-'], [class*='sidebar']").remove();

            // Pega o texto limpo e limita para ~8000 chars (suficiente para qualquer vaga)
            String text = doc.body().text();
            if (text.length() > 8000) {
                text = text.substring(0, 8000);
            }

            log.debug("Texto extraído da URL: {} chars", text.length());
            return text;

        } catch (IOException e) {
            log.error("Erro ao acessar URL {}: {}", url, e.getMessage());
            throw new BusinessException(
                    "Não foi possível acessar a URL informada. " +
                            "Verifique se o endereço está correto e tente novamente."
            );
        }
    }

    // -------------------------------------------------------------------------
    // Prompt
    // -------------------------------------------------------------------------

    private String buildPrompt(String pageText, String url) {
        return """
                Você é um extrator de dados de vagas de emprego. Analise o texto abaixo (extraído de uma página web)
                e extraia as informações da vaga em JSON.
                
                REGRAS:
                - Retorne APENAS JSON válido, sem markdown, sem texto extra
                - Se uma informação não estiver clara no texto, use null
                - workModel deve ser exatamente: "Remoto", "Híbrido", "Presencial" ou null
                - seniorityLevel deve ser exatamente: "Júnior", "Pleno", "Sênior", "Especialista" ou null
                - description: resumo/descrição da vaga (máx. 1000 chars)
                - requirements: requisitos técnicos e habilidades exigidas (máx. 800 chars)
                - salary: faixa salarial se mencionada, ou null
                - Escreva description e requirements em português
                
                FORMATO OBRIGATÓRIO:
                {
                  "title": "string ou null",
                  "company": "string ou null",
                  "location": "string ou null",
                  "description": "string ou null",
                  "requirements": "string ou null",
                  "salary": "string ou null",
                  "workModel": "Remoto" | "Híbrido" | "Presencial" | null,
                  "seniorityLevel": "Júnior" | "Pleno" | "Sênior" | "Especialista" | null
                }
                
                TEXTO DA PÁGINA:
                %s
                """.formatted(pageText);
    }

    // -------------------------------------------------------------------------
    // Parse da resposta
    // -------------------------------------------------------------------------

    private ImportedJobDTO parseResult(JsonNode node, String sourceUrl) {
        ImportedJobDTO dto = new ImportedJobDTO();

        dto.setTitle(textOrNull(node, "title"));
        dto.setCompany(textOrNull(node, "company"));
        dto.setLocation(textOrNull(node, "location"));
        dto.setDescription(textOrNull(node, "description"));
        dto.setRequirements(textOrNull(node, "requirements"));
        dto.setSalary(textOrNull(node, "salary"));
        dto.setSourceUrl(sourceUrl);

        // workModel — valida o valor
        String wm = textOrNull(node, "workModel");
        if (wm != null && (wm.equals("Remoto") || wm.equals("Híbrido") || wm.equals("Presencial"))) {
            dto.setWorkModel(wm);
        }

        // seniorityLevel — valida o valor
        String sl = textOrNull(node, "seniorityLevel");
        if (sl != null && (sl.equals("Júnior") || sl.equals("Pleno") || sl.equals("Sênior") || sl.equals("Especialista"))) {
            dto.setSeniorityLevel(sl);
        }

        log.info("Vaga importada: '{}' em '{}'", dto.getTitle(), dto.getCompany());
        return dto;
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isNull() || value.isMissingNode()) return null;
        String text = value.asText("").trim();
        return text.isBlank() ? null : text;
    }
}