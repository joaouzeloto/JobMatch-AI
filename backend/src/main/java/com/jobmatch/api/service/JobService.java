package com.jobmatch.api.service;

import com.jobmatch.api.dto.JobDTO;
import com.jobmatch.api.dto.JobResponseDTO;
import com.jobmatch.api.dto.PatchJobDTO;
import com.jobmatch.api.exception.ResourceNotFoundException;
import com.jobmatch.api.model.Job;
import com.jobmatch.api.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public List<JobResponseDTO> findAll() {
        return jobRepository.findAll().stream()
                .map(JobResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public JobResponseDTO findByIdAsDTO(Long id) {
        return JobResponseDTO.from(findById(id));
    }

    // Método interno que retorna a entidade — usado por outros services
    @Transactional(readOnly = true)
    public Job findById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga", id));
    }

    @Transactional
    public JobResponseDTO create(JobDTO dto) {
        Job job = Job.builder()
                .title(dto.getTitle())
                .company(dto.getCompany())
                .location(dto.getLocation())
                .description(dto.getDescription())
                .requirements(dto.getRequirements())
                .salary(dto.getSalary())
                .workModel(dto.getWorkModel())
                .seniorityLevel(dto.getSeniorityLevel())
                .sourceUrl(dto.getSourceUrl())
                .build();

        return JobResponseDTO.from(jobRepository.save(job));
    }

    /**
     * PUT — atualização completa. Todos os campos obrigatórios devem ser enviados.
     */
    @Transactional
    public JobResponseDTO update(Long id, JobDTO dto) {
        Job job = findById(id);

        job.setTitle(dto.getTitle());
        job.setCompany(dto.getCompany());
        job.setLocation(dto.getLocation());
        job.setDescription(dto.getDescription());
        job.setRequirements(dto.getRequirements());
        job.setSalary(dto.getSalary());
        job.setWorkModel(dto.getWorkModel());
        job.setSeniorityLevel(dto.getSeniorityLevel());
        job.setSourceUrl(dto.getSourceUrl());

        return JobResponseDTO.from(jobRepository.save(job));
    }

    /**
     * PATCH — atualização parcial. Apenas os campos enviados (não-nulos) são alterados.
     */
    @Transactional
    public JobResponseDTO partialUpdate(Long id, PatchJobDTO dto) {
        Job job = findById(id);

        if (dto.getTitle() != null)         job.setTitle(dto.getTitle());
        if (dto.getCompany() != null)        job.setCompany(dto.getCompany());
        if (dto.getLocation() != null)       job.setLocation(dto.getLocation());
        if (dto.getDescription() != null)    job.setDescription(dto.getDescription());
        if (dto.getRequirements() != null)   job.setRequirements(dto.getRequirements());
        if (dto.getSalary() != null)         job.setSalary(dto.getSalary());
        if (dto.getWorkModel() != null)      job.setWorkModel(dto.getWorkModel());
        if (dto.getSeniorityLevel() != null) job.setSeniorityLevel(dto.getSeniorityLevel());
        if (dto.getSourceUrl() != null)      job.setSourceUrl(dto.getSourceUrl());

        if (dto.getRequiredSkills() != null) {
            job.getRequiredSkills().clear();
            job.getRequiredSkills().addAll(dto.getRequiredSkills());
        }
        if (dto.getDesiredSkills() != null) {
            job.getDesiredSkills().clear();
            job.getDesiredSkills().addAll(dto.getDesiredSkills());
        }
        if (dto.getSoftSkills() != null) {
            job.getSoftSkills().clear();
            job.getSoftSkills().addAll(dto.getSoftSkills());
        }

        return JobResponseDTO.from(jobRepository.save(job));
    }

    @Transactional
    public void delete(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vaga", id);
        }
        jobRepository.deleteById(id);
    }
}