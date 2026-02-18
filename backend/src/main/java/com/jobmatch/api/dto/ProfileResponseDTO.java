package com.jobmatch.api.dto;

import com.jobmatch.api.model.Profile;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileResponseDTO {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String linkedInUrl;
    private String gitHubUrl;
    private String professionalSummary;
    private String education;
    private String additionalInfo;
    private List<SkillDTO> technicalSkills;
    private List<WorkExperienceDTO> workExperiences;
    private List<ProjectDTO> projects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProfileResponseDTO from(Profile profile) {
        List<SkillDTO> skills = profile.getTechnicalSkills().stream()
                .map(s -> SkillDTO.builder()
                        .name(s.getName())
                        .category(s.getCategory())
                        .proficiencyLevel(s.getProficiencyLevel())
                        .build())
                .collect(Collectors.toList());

        List<WorkExperienceDTO> experiences = profile.getWorkExperiences().stream()
                .map(e -> WorkExperienceDTO.builder()
                        .company(e.getCompany())
                        .position(e.getPosition())
                        .period(e.getPeriod())
                        .location(e.getLocation())
                        .responsibilities(e.getResponsibilities())
                        .build())
                .collect(Collectors.toList());

        List<ProjectDTO> projects = profile.getProjects().stream()
                .map(p -> ProjectDTO.builder()
                        .name(p.getName())
                        .description(p.getDescription())
                        .technologies(p.getTechnologies())
                        .build())
                .collect(Collectors.toList());

        return ProfileResponseDTO.builder()
                .id(profile.getId())
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .city(profile.getCity())
                .linkedInUrl(profile.getLinkedInUrl())
                .gitHubUrl(profile.getGitHubUrl())
                .professionalSummary(profile.getProfessionalSummary())
                .education(profile.getEducation())
                .additionalInfo(profile.getAdditionalInfo())
                .technicalSkills(skills)
                .workExperiences(experiences)
                .projects(projects)
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}