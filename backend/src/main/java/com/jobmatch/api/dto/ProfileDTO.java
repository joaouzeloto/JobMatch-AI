package com.jobmatch.api.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileDTO {
    
    @NotBlank(message = "Nome completo é obrigatório")
    @Size(max = 200, message = "Nome deve ter no máximo 200 caracteres")
    private String fullName;
    
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    @Size(max = 200, message = "Email deve ter no máximo 200 caracteres")
    private String email;
    
    @NotBlank(message = "Telefone é obrigatório")
    @Size(max = 50, message = "Telefone deve ter no máximo 50 caracteres")
    private String phone;
    
    private String city;
    private String linkedInUrl;
    private String gitHubUrl;
    private String professionalSummary;
    private String education;
    private String additionalInfo;
    
    @Builder.Default
    private List<SkillDTO> technicalSkills = new ArrayList<>();
    
    @Builder.Default
    private List<WorkExperienceDTO> workExperiences = new ArrayList<>();
    
    @Builder.Default
    private List<ProjectDTO> projects = new ArrayList<>();
}

