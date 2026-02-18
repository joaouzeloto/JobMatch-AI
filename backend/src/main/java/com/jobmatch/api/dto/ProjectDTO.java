package com.jobmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDTO {
    @NotBlank(message = "Nome do projeto é obrigatório")
    private String name;
    
    private String description;
    
    @Builder.Default
    private List<String> technologies = new ArrayList<>();
}
