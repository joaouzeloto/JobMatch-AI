package com.jobmatch.api.controller;

import com.jobmatch.api.dto.AnalyzeJobRequest;
import com.jobmatch.api.dto.MatchResultResponseDTO;
import com.jobmatch.api.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AnalysisController {
    
    private final AnalysisService analysisService;
    
    @PostMapping("/analyze")
    public ResponseEntity<MatchResultResponseDTO> analyzeJob(@Valid @RequestBody AnalyzeJobRequest request) {
        MatchResultResponseDTO result = analysisService.analyzeJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    @GetMapping("/history/{profileId}")
    public ResponseEntity<List<MatchResultResponseDTO>> getAnalysisHistory(@PathVariable Long profileId) {
        List<MatchResultResponseDTO> history = analysisService.getAnalysisHistory(profileId);
        return ResponseEntity.ok(history);
    }
    
    @GetMapping("/result/{id}")
    public ResponseEntity<MatchResultResponseDTO> getAnalysisResult(@PathVariable Long id) {
        MatchResultResponseDTO result = analysisService.getAnalysisResult(id);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/resume/generate/{matchResultId}")
    public ResponseEntity<byte[]> generateResume(@PathVariable Long matchResultId) {
        byte[] pdfBytes = analysisService.generateResume(matchResultId);
        
        String filename = String.format("Curriculo_JobMatch_%s.pdf",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(pdfBytes.length);
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }
}
