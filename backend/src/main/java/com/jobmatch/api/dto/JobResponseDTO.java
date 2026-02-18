package com.jobmatch.api.dto;

import com.jobmatch.api.model.Job;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponseDTO {

    private Long id;
    private String title;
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
    private LocalDateTime createdAt;

    public static JobResponseDTO from(Job job) {
        return JobResponseDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .requiredSkills(job.getRequiredSkills())
                .desiredSkills(job.getDesiredSkills())
                .softSkills(job.getSoftSkills())
                .salary(job.getSalary())
                .workModel(job.getWorkModel())
                .seniorityLevel(job.getSeniorityLevel())
                .sourceUrl(job.getSourceUrl())
                .createdAt(job.getCreatedAt())
                .build();
    }
}