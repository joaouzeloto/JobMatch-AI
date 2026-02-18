package com.jobmatch.api.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {
    @NotBlank(message = "Nome da skill é obrigatório")
    private String name;
    
    @NotBlank(message = "Categoria é obrigatória")
    private String category;
    
    @NotNull(message = "Nível de proficiência é obrigatório")
    @Min(value = 1, message = "Nível deve ser entre 1 e 5")
    @Max(value = 5, message = "Nível deve ser entre 1 e 5")
    private Integer proficiencyLevel;
}
