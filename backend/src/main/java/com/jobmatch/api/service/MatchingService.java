package com.jobmatch.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobmatch.api.exception.BusinessException;
import com.jobmatch.api.model.Job;
import com.jobmatch.api.model.MatchResult;
import com.jobmatch.api.model.Profile;
import com.jobmatch.api.model.Skill;
import com.jobmatch.api.model.WorkExperience;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de análise de compatibilidade entre perfil e vaga.
 * Usa o Gemini para análise inteligente — reconhece sinônimos, variações de versão
 * e contexto de experiência, ao contrário de abordagens baseadas em regex/lista fixa.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchingService {

    private final GeminiService geminiService;

    public MatchResult analyzeMatch(Profile profile, Job job) {
        String prompt = buildAnalysisPrompt(profile, job);
        log.info("Iniciando análise de compatibilidade via Gemini: perfil '{}' x vaga '{}'",
                profile.getFullName(), job.getTitle());

        JsonNode result;
        try {
            result = geminiService.generateJson(prompt);
        } catch (BusinessException e) {
            log.error("Falha na análise Gemini: {}", e.getMessage());
            throw e;
        }

        return parseGeminiResult(result, profile, job);
    }

    // -------------------------------------------------------------------------
    // Prompt de análise
    // -------------------------------------------------------------------------

    private String buildAnalysisPrompt(Profile profile, Job job) {
        String profileText = buildProfileText(profile);
        String jobText = buildJobText(job);

        return """
                Você é um especialista em recrutamento tech. Analise a compatibilidade entre o perfil do candidato e a vaga.
                
                REGRAS:
                - Retorne APENAS JSON válido, sem markdown, sem texto extra
                - overallScore, technicalScore, softSkillsScore: inteiros de 0 a 100
                - compatibilityLevel: exatamente "Alta", "Média" ou "Baixa"
                - matchedSkills: skills técnicas que o candidato possui E a vaga pede (use o nome exato da vaga quando possível)
                - missingSkills: skills que a vaga exige mas o candidato não demonstrou
                - matchedSoftSkills: soft skills compatíveis entre candidato e vaga
                - adaptedSummary: parágrafo profissional de 3-5 linhas para o objetivo profissional do currículo.
                  Deve mencionar tecnologias reais do candidato relevantes à vaga, experiência real e aspirações alinhadas com a empresa.
                  Escreva em 1ª pessoa, tom formal, em português.
                - analysisNotes: breve parecer (2-3 frases) explicando os pontos fortes e gaps principais
                
                FORMATO OBRIGATÓRIO:
                {
                  "overallScore": number,
                  "technicalScore": number,
                  "softSkillsScore": number,
                  "compatibilityLevel": "Alta" | "Média" | "Baixa",
                  "matchedSkills": ["string"],
                  "missingSkills": ["string"],
                  "matchedSoftSkills": ["string"],
                  "adaptedSummary": "string",
                  "analysisNotes": "string"
                }
                
                === PERFIL DO CANDIDATO ===
                %s
                
                === VAGA ===
                %s
                """.formatted(profileText, jobText);
    }

    private String buildProfileText(Profile profile) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nome: ").append(profile.getFullName()).append("\n");

        if (profile.getProfessionalSummary() != null) {
            sb.append("Resumo: ").append(profile.getProfessionalSummary()).append("\n");
        }

        if (profile.getEducation() != null) {
            sb.append("Formação: ").append(profile.getEducation()).append("\n");
        }

        if (!profile.getTechnicalSkills().isEmpty()) {
            sb.append("\nCompetências técnicas:\n");
            profile.getTechnicalSkills().stream()
                    .collect(Collectors.groupingBy(Skill::getCategory))
                    .forEach((category, skills) -> {
                        String skillNames = skills.stream()
                                .map(s -> s.getName() + " (nível " + s.getProficiencyLevel() + "/5)")
                                .collect(Collectors.joining(", "));
                        sb.append("  ").append(category).append(": ").append(skillNames).append("\n");
                    });
        }

        if (!profile.getWorkExperiences().isEmpty()) {
            sb.append("\nExperiências:\n");
            for (WorkExperience exp : profile.getWorkExperiences()) {
                sb.append("  • ").append(exp.getPosition()).append(" em ").append(exp.getCompany())
                        .append(" (").append(exp.getPeriod()).append(")\n");
                if (!exp.getResponsibilities().isEmpty()) {
                    exp.getResponsibilities().forEach(r ->
                            sb.append("    - ").append(r).append("\n"));
                }
            }
        }

        if (!profile.getProjects().isEmpty()) {
            sb.append("\nProjetos:\n");
            profile.getProjects().forEach(p -> {
                sb.append("  • ").append(p.getName());
                if (!p.getTechnologies().isEmpty()) {
                    sb.append(" | Techs: ").append(String.join(", ", p.getTechnologies()));
                }
                if (p.getDescription() != null) {
                    sb.append("\n    ").append(p.getDescription());
                }
                sb.append("\n");
            });
        }

        if (profile.getAdditionalInfo() != null) {
            sb.append("\nInformações adicionais: ").append(profile.getAdditionalInfo()).append("\n");
        }

        return sb.toString();
    }

    private String buildJobText(Job job) {
        StringBuilder sb = new StringBuilder();
        sb.append("Título: ").append(job.getTitle()).append("\n");
        sb.append("Empresa: ").append(job.getCompany()).append("\n");

        if (job.getSeniorityLevel() != null) {
            sb.append("Senioridade: ").append(job.getSeniorityLevel()).append("\n");
        }
        if (job.getWorkModel() != null) {
            sb.append("Modelo: ").append(job.getWorkModel()).append("\n");
        }
        if (job.getLocation() != null) {
            sb.append("Localização: ").append(job.getLocation()).append("\n");
        }
        if (job.getDescription() != null) {
            sb.append("\nDescrição:\n").append(job.getDescription()).append("\n");
        }
        if (job.getRequirements() != null) {
            sb.append("\nRequisitos:\n").append(job.getRequirements()).append("\n");
        }
        if (!job.getRequiredSkills().isEmpty()) {
            sb.append("\nSkills obrigatórias: ").append(String.join(", ", job.getRequiredSkills())).append("\n");
        }
        if (!job.getDesiredSkills().isEmpty()) {
            sb.append("Skills desejáveis: ").append(String.join(", ", job.getDesiredSkills())).append("\n");
        }
        if (!job.getSoftSkills().isEmpty()) {
            sb.append("Soft skills: ").append(String.join(", ", job.getSoftSkills())).append("\n");
        }

        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Parse da resposta do Gemini
    // -------------------------------------------------------------------------

    private MatchResult parseGeminiResult(JsonNode node, Profile profile, Job job) {
        int overallScore     = clamp(node.path("overallScore").asInt(50));
        int technicalScore   = clamp(node.path("technicalScore").asInt(50));
        int softSkillsScore  = clamp(node.path("softSkillsScore").asInt(50));
        String compLevel     = node.path("compatibilityLevel").asText("Média");
        String adaptedSummary = node.path("adaptedSummary").asText(null);
        String analysisNotes  = node.path("analysisNotes").asText(null);

        List<String> matchedSkills     = parseStringList(node.path("matchedSkills"));
        List<String> missingSkills     = parseStringList(node.path("missingSkills"));
        List<String> matchedSoftSkills = parseStringList(node.path("matchedSoftSkills"));

        // Valida compatibilityLevel
        if (!compLevel.equals("Alta") && !compLevel.equals("Média") && !compLevel.equals("Baixa")) {
            compLevel = overallScore >= 70 ? "Alta" : overallScore >= 50 ? "Média" : "Baixa";
        }

        log.info("Análise concluída: score={}, nível={}, skills={} match/{} missing",
                overallScore, compLevel, matchedSkills.size(), missingSkills.size());

        return MatchResult.builder()
                .profile(profile)
                .job(job)
                .overallScore(overallScore)
                .technicalScore(technicalScore)
                .softSkillsScore(softSkillsScore)
                .compatibilityLevel(compLevel)
                .matchedSkills(matchedSkills)
                .missingSkills(missingSkills)
                .matchedSoftSkills(matchedSoftSkills)
                .adaptedSummary(adaptedSummary)
                .analysisNotes(analysisNotes)
                .build();
    }

    private List<String> parseStringList(JsonNode node) {
        List<String> list = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                String value = item.asText("").trim();
                if (!value.isBlank()) {
                    list.add(value);
                }
            }
        }
        return list;
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}