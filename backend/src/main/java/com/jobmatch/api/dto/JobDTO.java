package com.jobmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDTO {
    
    @NotBlank(message = "Título da vaga é obrigatório")
    @Size(max = 300, message = "Título deve ter no máximo 300 caracteres")
    private String title;
    
    @NotBlank(message = "Nome da empresa é obrigatório")
    @Size(max = 200, message = "Nome da empresa deve ter no máximo 200 caracteres")
    private String company;
    
    private String location;
    private String description;
    private String requirements;
    private String salary;
    private String workModel;
    private String seniorityLevel;
    private String sourceUrl;
}
