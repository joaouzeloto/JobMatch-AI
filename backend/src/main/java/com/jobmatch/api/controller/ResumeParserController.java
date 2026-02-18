package com.jobmatch.api.controller;

import com.jobmatch.api.dto.ParsedResumeDTO;
import com.jobmatch.api.service.GeminiRateLimiterService;
import com.jobmatch.api.service.ResumeParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ResumeParserController {

    private final ResumeParserService resumeParserService;
    private final GeminiRateLimiterService rateLimiter;

    /**
     * POST /api/resume/parse
     * Recebe um PDF e retorna os dados estruturados para preencher o formulário.
     *
     * Exemplo de uso no frontend:
     *   const formData = new FormData();
     *   formData.append('file', pdfFile);
     *   axios.post('/api/resume/parse', formData);
     */
    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ParsedResumeDTO> parseResume(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo PDF não pode estar vazio.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new IllegalArgumentException("Apenas arquivos PDF são aceitos.");
        }

        ParsedResumeDTO result = resumeParserService.parseResume(file);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/resume/usage
     * Retorna o uso atual do dia — útil para exibir no frontend.
     */
    @GetMapping("/usage")
    public ResponseEntity<Map<String, Object>> getUsage() {
        return ResponseEntity.ok(Map.of(
                "usedToday", rateLimiter.getTodayUsage(),
                "dailyLimit", rateLimiter.getDailyLimit(),
                "remaining",  rateLimiter.getDailyLimit() - rateLimiter.getTodayUsage()
        ));
    }
}