package com.jobmatch.api.service;

import com.jobmatch.api.dto.PatchProfileDTO;
import com.jobmatch.api.dto.ProfileDTO;
import com.jobmatch.api.dto.ProfileResponseDTO;
import com.jobmatch.api.exception.BusinessException;
import com.jobmatch.api.exception.ResourceNotFoundException;
import com.jobmatch.api.model.*;
import com.jobmatch.api.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public List<ProfileResponseDTO> findAll() {
        return profileRepository.findAll().stream()
                .map(ProfileResponseDTO::from)
                .collect(Collectors.toList());
    }

    /**
     * CORRIGIDO: Carrega as três coleções em queries separadas e as mescla
     * manualmente no mesmo objeto, evitando MultipleBagFetchException e
     * eliminando o problema de resultados descartados da versão anterior.
     */
    @Transactional(readOnly = true)
    public Profile findById(Long id) {
        Profile profile = profileRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil", id));

        // Carrega as outras coleções e popula o objeto já gerenciado
        profileRepository.findByIdWithWorkExperiences(id)
                .ifPresent(p -> profile.setWorkExperiences(p.getWorkExperiences()));

        profileRepository.findByIdWithProjects(id)
                .ifPresent(p -> profile.setProjects(p.getProjects()));

        return profile;
    }

    @Transactional(readOnly = true)
    public ProfileResponseDTO findByIdAsDTO(Long id) {
        return ProfileResponseDTO.from(findById(id));
    }

    @Transactional
    public ProfileResponseDTO create(ProfileDTO dto) {
        if (profileRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Já existe um perfil com o email: " + dto.getEmail());
        }

        Profile profile = buildProfileFromDTO(dto);
        return ProfileResponseDTO.from(profileRepository.save(profile));
    }

    /**
     * PUT — atualização completa. Todos os campos obrigatórios devem ser enviados.
     * CORRIGIDO: valida email duplicado apenas quando o email realmente mudou.
     */
    @Transactional
    public ProfileResponseDTO update(Long id, ProfileDTO dto) {
        Profile profile = findById(id);

        // Verifica duplicata de email apenas se o email foi alterado
        if (!profile.getEmail().equalsIgnoreCase(dto.getEmail())
                && profileRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Já existe um perfil com o email: " + dto.getEmail());
        }

        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setCity(dto.getCity());
        profile.setLinkedInUrl(dto.getLinkedInUrl());
        profile.setGitHubUrl(dto.getGitHubUrl());
        profile.setProfessionalSummary(dto.getProfessionalSummary());
        profile.setEducation(dto.getEducation());
        profile.setAdditionalInfo(dto.getAdditionalInfo());

        applySkills(profile, dto.getTechnicalSkills() != null
                ? dto.getTechnicalSkills().stream()
                .map(s -> Skill.builder().name(s.getName()).category(s.getCategory())
                        .proficiencyLevel(s.getProficiencyLevel()).profile(profile).build())
                .collect(Collectors.toList())
                : List.of());

        applyExperiences(profile, dto.getWorkExperiences() != null
                ? dto.getWorkExperiences().stream()
                .map(e -> WorkExperience.builder().company(e.getCompany()).position(e.getPosition())
                        .period(e.getPeriod()).location(e.getLocation())
                        .responsibilities(e.getResponsibilities()).profile(profile).build())
                .collect(Collectors.toList())
                : List.of());

        applyProjects(profile, dto.getProjects() != null
                ? dto.getProjects().stream()
                .map(p -> Project.builder().name(p.getName()).description(p.getDescription())
                        .technologies(p.getTechnologies()).profile(profile).build())
                .collect(Collectors.toList())
                : List.of());

        return ProfileResponseDTO.from(profileRepository.save(profile));
    }

    /**
     * PATCH — atualização parcial. Apenas os campos não-nulos são alterados.
     */
    @Transactional
    public ProfileResponseDTO partialUpdate(Long id, PatchProfileDTO dto) {
        Profile profile = findById(id);

        if (dto.getEmail() != null && !profile.getEmail().equalsIgnoreCase(dto.getEmail())
                && profileRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Já existe um perfil com o email: " + dto.getEmail());
        }

        if (dto.getFullName() != null)            profile.setFullName(dto.getFullName());
        if (dto.getEmail() != null)               profile.setEmail(dto.getEmail());
        if (dto.getPhone() != null)               profile.setPhone(dto.getPhone());
        if (dto.getCity() != null)                profile.setCity(dto.getCity());
        if (dto.getLinkedInUrl() != null)         profile.setLinkedInUrl(dto.getLinkedInUrl());
        if (dto.getGitHubUrl() != null)           profile.setGitHubUrl(dto.getGitHubUrl());
        if (dto.getProfessionalSummary() != null) profile.setProfessionalSummary(dto.getProfessionalSummary());
        if (dto.getEducation() != null)           profile.setEducation(dto.getEducation());
        if (dto.getAdditionalInfo() != null)      profile.setAdditionalInfo(dto.getAdditionalInfo());

        if (dto.getTechnicalSkills() != null) {
            applySkills(profile, dto.getTechnicalSkills().stream()
                    .map(s -> Skill.builder().name(s.getName()).category(s.getCategory())
                            .proficiencyLevel(s.getProficiencyLevel()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        if (dto.getWorkExperiences() != null) {
            applyExperiences(profile, dto.getWorkExperiences().stream()
                    .map(e -> WorkExperience.builder().company(e.getCompany()).position(e.getPosition())
                            .period(e.getPeriod()).location(e.getLocation())
                            .responsibilities(e.getResponsibilities()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        if (dto.getProjects() != null) {
            applyProjects(profile, dto.getProjects().stream()
                    .map(p -> Project.builder().name(p.getName()).description(p.getDescription())
                            .technologies(p.getTechnologies()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        return ProfileResponseDTO.from(profileRepository.save(profile));
    }

    @Transactional
    public void delete(Long id) {
        if (!profileRepository.existsById(id)) {
            throw new ResourceNotFoundException("Perfil", id);
        }
        profileRepository.deleteById(id);
    }

    // -------------------------------------------------------------------------
    // Helpers privados
    // -------------------------------------------------------------------------

    private Profile buildProfileFromDTO(ProfileDTO dto) {
        Profile profile = Profile.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .city(dto.getCity())
                .linkedInUrl(dto.getLinkedInUrl())
                .gitHubUrl(dto.getGitHubUrl())
                .professionalSummary(dto.getProfessionalSummary())
                .education(dto.getEducation())
                .additionalInfo(dto.getAdditionalInfo())
                .build();

        if (dto.getTechnicalSkills() != null) {
            profile.setTechnicalSkills(dto.getTechnicalSkills().stream()
                    .map(s -> Skill.builder().name(s.getName()).category(s.getCategory())
                            .proficiencyLevel(s.getProficiencyLevel()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        if (dto.getWorkExperiences() != null) {
            profile.setWorkExperiences(dto.getWorkExperiences().stream()
                    .map(e -> WorkExperience.builder().company(e.getCompany()).position(e.getPosition())
                            .period(e.getPeriod()).location(e.getLocation())
                            .responsibilities(e.getResponsibilities()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        if (dto.getProjects() != null) {
            profile.setProjects(dto.getProjects().stream()
                    .map(p -> Project.builder().name(p.getName()).description(p.getDescription())
                            .technologies(p.getTechnologies()).profile(profile).build())
                    .collect(Collectors.toList()));
        }

        return profile;
    }

    private void applySkills(Profile profile, List<Skill> newSkills) {
        profile.getTechnicalSkills().clear();
        profile.getTechnicalSkills().addAll(newSkills);
    }

    private void applyExperiences(Profile profile, List<WorkExperience> newExperiences) {
        profile.getWorkExperiences().clear();
        profile.getWorkExperiences().addAll(newExperiences);
    }

    private void applyProjects(Profile profile, List<Project> newProjects) {
        profile.getProjects().clear();
        profile.getProjects().addAll(newProjects);
    }
}