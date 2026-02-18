package com.jobmatch.api.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO retornado pelo endpoint de parse de currículo.
 * Contém os dados extraídos do PDF pelo Gemini, prontos para
 * preencher o formulário de criação/edição de perfil no frontend.
 *
 * Campos não encontrados no currículo são retornados como null ou lista vazia.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParsedResumeDTO {

    // Dados pessoais
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String linkedInUrl;
    private String gitHubUrl;

    // Texto livre
    private String professionalSummary;
    private String education;
    private String additionalInfo;

    // Coleções estruturadas
    @Builder.Default
    private List<SkillDTO> technicalSkills = new ArrayList<>();

    @Builder.Default
    private List<WorkExperienceDTO> workExperiences = new ArrayList<>();

    @Builder.Default
    private List<ProjectDTO> projects = new ArrayList<>();

    // Metadados do parse
    private int requestsUsedToday;
    private int dailyLimit;
}