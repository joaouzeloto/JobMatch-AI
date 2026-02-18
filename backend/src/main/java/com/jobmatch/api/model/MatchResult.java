package com.jobmatch.api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "match_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false)
    private Integer overallScore; // 0-100

    @Column(nullable = false)
    private Integer technicalScore; // 0-100

    @Column(nullable = false)
    private Integer softSkillsScore; // 0-100

    @Column(nullable = false, length = 50)
    private String compatibilityLevel; // Alta, Média, Baixa

    @ElementCollection
    @CollectionTable(name = "matched_skills", joinColumns = @JoinColumn(name = "match_result_id"))
    @Column(name = "skill")
    @Builder.Default
    private List<String> matchedSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "missing_skills", joinColumns = @JoinColumn(name = "match_result_id"))
    @Column(name = "skill")
    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "matched_soft_skills", joinColumns = @JoinColumn(name = "match_result_id"))
    @Column(name = "soft_skill")
    @Builder.Default
    private List<String> matchedSoftSkills = new ArrayList<>();

    /**
     * Sumário profissional gerado pelo Gemini,
     * adaptado especificamente para a vaga analisada.
     * Usado como "Objetivo Profissional" no PDF gerado.
     */
    @Column(columnDefinition = "TEXT")
    private String adaptedSummary;

    /**
     * Parecer do Gemini sobre os pontos fortes e gaps do candidato para a vaga.
     * Exibido na tela de resultado da análise.
     */
    @Column(columnDefinition = "TEXT")
    private String analysisNotes;

    private String resumeFilePath;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;
}