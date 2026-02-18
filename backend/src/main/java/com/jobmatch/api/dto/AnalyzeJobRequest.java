package com.jobmatch.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeJobRequest {
    
    @NotNull(message = "ID do perfil é obrigatório")
    private Long profileId;
    
    @NotNull(message = "ID da vaga é obrigatório")
    private Long jobId;
}
