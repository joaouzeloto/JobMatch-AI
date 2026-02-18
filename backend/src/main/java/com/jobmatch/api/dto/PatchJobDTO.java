package com.jobmatch.api.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

/**
 * DTO para atualização parcial de vaga (PATCH).
 * Todos os campos são opcionais — apenas os campos não-nulos serão atualizados.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatchJobDTO {

    @Size(max = 300, message = "Título deve ter no máximo 300 caracteres")
    private String title;

    @Size(max = 200, message = "Nome da empresa deve ter no máximo 200 caracteres")
    private String company;

    private String location;
    private String description;
    private String requirements;
    private List<String> requiredSkills;
    private List<String> desiredSkills;
    private List<String> softSkills;
    private String salary;
    private String workModel;
    private String seniorityLevel;
    private String sourceUrl;
}