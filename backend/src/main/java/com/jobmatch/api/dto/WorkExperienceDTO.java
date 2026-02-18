package com.jobmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkExperienceDTO {
    @NotBlank(message = "Nome da empresa é obrigatório")
    private String company;
    
    @NotBlank(message = "Cargo é obrigatório")
    private String position;
    
    @NotBlank(message = "Período é obrigatório")
    private String period;
    
    private String location;
    
    @Builder.Default
    private List<String> responsibilities = new ArrayList<>();
}
