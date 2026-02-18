package com.jobmatch.api.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResultResponseDTO {
    private Long id;
    private Integer overallScore;
    private Integer technicalScore;
    private Integer softSkillsScore;
    private String compatibilityLevel;

    @Builder.Default
    private List<String> matchedSkills = new ArrayList<>();

    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();

    @Builder.Default
    private List<String> matchedSoftSkills = new ArrayList<>();

    /** Sumário profissional gerado pelo Gemini, adaptado para a vaga. */
    private String adaptedSummary;

    /** Parecer analítico: pontos fortes e gaps do candidato. */
    private String analysisNotes;

    private String jobTitle;
    private String company;
    private LocalDateTime analyzedAt;
}