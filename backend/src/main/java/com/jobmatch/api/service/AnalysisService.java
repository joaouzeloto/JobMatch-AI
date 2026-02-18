package com.jobmatch.api.service;

import com.jobmatch.api.dto.AnalyzeJobRequest;
import com.jobmatch.api.dto.MatchResultResponseDTO;
import com.jobmatch.api.model.Job;
import com.jobmatch.api.model.MatchResult;
import com.jobmatch.api.model.Profile;
import com.jobmatch.api.repository.MatchResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final MatchResultRepository matchResultRepository;
    private final ProfileService profileService;
    private final JobService jobService;
    private final MatchingService matchingService;
    private final PdfGeneratorService pdfGeneratorService;

    @Transactional
    public MatchResultResponseDTO analyzeJob(AnalyzeJobRequest request) {
        Profile profile = profileService.findById(request.getProfileId());
        Job job = jobService.findById(request.getJobId());

        // Análise completa via Gemini (scores + sumário adaptado)
        MatchResult matchResult = matchingService.analyzeMatch(profile, job);

        matchResult = matchResultRepository.save(matchResult);

        return toResponseDTO(matchResult);
    }

    @Transactional(readOnly = true)
    public List<MatchResultResponseDTO> getAnalysisHistory(Long profileId) {
        return matchResultRepository.findByProfileIdOrderByAnalyzedAtDesc(profileId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MatchResultResponseDTO getAnalysisResult(Long id) {
        MatchResult result = matchResultRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Resultado de análise não encontrado com ID: " + id));
        return toResponseDTO(result);
    }

    @Transactional(readOnly = true)
    public byte[] generateResume(Long matchResultId) {
        MatchResult matchResult = matchResultRepository.findByIdWithDetails(matchResultId)
                .orElseThrow(() -> new RuntimeException("Resultado de análise não encontrado com ID: " + matchResultId));

        Profile profile = matchResult.getProfile();
        Job job = matchResult.getJob();

        // Usa o sumário gerado pelo Gemini durante a análise.
        // Se por algum motivo estiver nulo (registros antigos), usa o sumário original do perfil.
        String summaryToUse = matchResult.getAdaptedSummary() != null
                ? matchResult.getAdaptedSummary()
                : profile.getProfessionalSummary();

        return pdfGeneratorService.generateResume(profile, job, matchResult, summaryToUse);
    }

    // -------------------------------------------------------------------------
    // Mapeamento
    // -------------------------------------------------------------------------

    private MatchResultResponseDTO toResponseDTO(MatchResult matchResult) {
        return MatchResultResponseDTO.builder()
                .id(matchResult.getId())
                .overallScore(matchResult.getOverallScore())
                .technicalScore(matchResult.getTechnicalScore())
                .softSkillsScore(matchResult.getSoftSkillsScore())
                .compatibilityLevel(matchResult.getCompatibilityLevel())
                .matchedSkills(matchResult.getMatchedSkills())
                .missingSkills(matchResult.getMissingSkills())
                .matchedSoftSkills(matchResult.getMatchedSoftSkills())
                .adaptedSummary(matchResult.getAdaptedSummary())
                .analysisNotes(matchResult.getAnalysisNotes())
                .jobTitle(matchResult.getJob().getTitle())
                .company(matchResult.getJob().getCompany())
                .analyzedAt(matchResult.getAnalyzedAt())
                .build();
    }
}