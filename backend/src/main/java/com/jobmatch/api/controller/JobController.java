package com.jobmatch.api.controller;

import com.jobmatch.api.dto.JobDTO;
import com.jobmatch.api.dto.JobResponseDTO;
import com.jobmatch.api.dto.PatchJobDTO;
import com.jobmatch.api.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class JobController {

    private final JobService jobService;

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllJobs() {
        return ResponseEntity.ok(jobService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponseDTO> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.findByIdAsDTO(id));
    }

    @PostMapping
    public ResponseEntity<JobResponseDTO> createJob(@Valid @RequestBody JobDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(dto));
    }

    /**
     * PUT /api/job/{id} — atualização completa (todos os campos obrigatórios devem ser enviados).
     */
    @PutMapping("/{id}")
    public ResponseEntity<JobResponseDTO> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobDTO dto) {
        return ResponseEntity.ok(jobService.update(id, dto));
    }

    /**
     * PATCH /api/job/{id} — atualização parcial (apenas os campos desejados).
     * Exemplo: { "salary": "R$ 8.000", "workModel": "Remoto" }
     */
    @PatchMapping("/{id}")
    public ResponseEntity<JobResponseDTO> patchJob(
            @PathVariable Long id,
            @Valid @RequestBody PatchJobDTO dto) {
        return ResponseEntity.ok(jobService.partialUpdate(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        jobService.delete(id);
        return ResponseEntity.noContent().build();
    }
}