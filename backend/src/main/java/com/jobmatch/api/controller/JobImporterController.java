package com.jobmatch.api.controller;

import com.jobmatch.api.dto.ImportedJobDTO;
import com.jobmatch.api.service.JobImporterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
public class JobImporterController {

    private final JobImporterService jobImporterService;

    /**
     * Importa dados de uma vaga a partir de uma URL.
     *
     * Body: { "url": "https://..." }
     * Retorna: ImportedJobDTO com os campos extraídos
     */
    @PostMapping("/import-url")
    public ResponseEntity<ImportedJobDTO> importFromUrl(@RequestBody Map<String, String> body) {
        String url = body.get("url");

        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        ImportedJobDTO result = jobImporterService.importFromUrl(url.trim());
        return ResponseEntity.ok(result);
    }
}