package com.jobmatch.api.service;

import com.jobmatch.api.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controla o limite diário de requisições à API do Gemini.
 *
 * Formato do arquivo gemini_usage.txt:
 * linha 1 → data de hoje (yyyy-MM-dd)
 * linha 2 → número de requisições feitas no dia
 *
 * A cada requisição:
 *  - Se a data mudou → zera o contador
 *  - Se o contador >= limite → lança exceção (bloqueia)
 *  - Caso contrário → incrementa e salva
 */
@Slf4j
@Service
public class GeminiRateLimiterService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Value("${gemini.rate-limit.daily:1000}")
    private int dailyLimit;

    @Value("${gemini.rate-limit.file:gemini_usage.txt}")
    private String usageFilePath;

    /**
     * Verifica se ainda há cota disponível e incrementa o contador.
     * Deve ser chamado ANTES de cada requisição ao Gemini.
     *
     * @throws BusinessException se o limite diário foi atingido
     */
    public synchronized void checkAndIncrement() {
        Path path = Paths.get(usageFilePath);
        String today = LocalDate.now().format(DATE_FMT);

        int currentCount = readCurrentCount(path, today);

        if (currentCount >= dailyLimit) {
            log.warn("Limite diário do Gemini atingido: {}/{} em {}", currentCount, dailyLimit, today);
            throw new BusinessException(
                    String.format("Limite diário de análises de currículo atingido (%d/%d). Tente novamente amanhã.",
                            currentCount, dailyLimit)
            );
        }

        int newCount = currentCount + 1;
        writeUsage(path, today, newCount);
        log.info("Gemini API — uso do dia {}: {}/{}", today, newCount, dailyLimit);
    }

    /**
     * Retorna quantas requisições foram feitas hoje (apenas para consulta).
     */
    public synchronized int getTodayUsage() {
        Path path = Paths.get(usageFilePath);
        String today = LocalDate.now().format(DATE_FMT);
        return readCurrentCount(path, today);
    }

    /**
     * Retorna o limite diário configurado.
     */
    public int getDailyLimit() {
        return dailyLimit;
    }

    // -------------------------------------------------------------------------
    // Helpers privados
    // -------------------------------------------------------------------------

    private int readCurrentCount(Path path, String today) {
        try {
            if (!Files.exists(path)) {
                return 0;
            }

            List<String> lines = Files.readAllLines(path);

            if (lines.size() < 2) {
                return 0;
            }

            String savedDate  = lines.get(0).trim();
            String savedCount = lines.get(1).trim();

            // Se a data mudou, o contador recomeça do zero
            if (!today.equals(savedDate)) {
                log.info("Novo dia detectado (era {}, agora é {}). Resetando contador do Gemini.", savedDate, today);
                return 0;
            }

            return Integer.parseInt(savedCount);

        } catch (IOException | NumberFormatException e) {
            log.error("Erro ao ler arquivo de uso do Gemini: {}. Assumindo contador 0.", e.getMessage());
            return 0;
        }
    }

    private void writeUsage(Path path, String date, int count) {
        try {
            Files.writeString(path, date + "\n" + count);
        } catch (IOException e) {
            // Loga mas não bloqueia — a requisição pode prosseguir
            log.error("Erro ao salvar arquivo de uso do Gemini: {}", e.getMessage());
        }
    }
}