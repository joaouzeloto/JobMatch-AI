package com.jobmatch.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

/**
 * DTO para atualização parcial de perfil (PATCH).
 * Todos os campos são opcionais — apenas os campos não-nulos serão atualizados.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatchProfileDTO {

    @Size(max = 200, message = "Nome deve ter no máximo 200 caracteres")
    private String fullName;

    @Email(message = "Email deve ser válido")
    @Size(max = 200, message = "Email deve ter no máximo 200 caracteres")
    private String email;

    @Size(max = 50, message = "Telefone deve ter no máximo 50 caracteres")
    private String phone;

    private String city;
    private String linkedInUrl;
    private String gitHubUrl;
    private String professionalSummary;
    private String education;
    private String additionalInfo;

    @Valid
    private List<SkillDTO> technicalSkills;

    @Valid
    private List<WorkExperienceDTO> workExperiences;

    @Valid
    private List<ProjectDTO> projects;
}