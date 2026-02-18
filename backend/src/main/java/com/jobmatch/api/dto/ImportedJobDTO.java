package com.jobmatch.api.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportedJobDTO {
    private String title;
    private String company;
    private String location;
    private String description;
    private String requirements;
    private String salary;
    private String workModel;
    private String seniorityLevel;
    private String sourceUrl;
}