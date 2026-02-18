package com.jobmatch.api.controller;

import com.jobmatch.api.dto.PatchProfileDTO;
import com.jobmatch.api.dto.ProfileDTO;
import com.jobmatch.api.dto.ProfileResponseDTO;
import com.jobmatch.api.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<List<ProfileResponseDTO>> getAllProfiles() {
        return ResponseEntity.ok(profileService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponseDTO> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(profileService.findByIdAsDTO(id));
    }

    @PostMapping
    public ResponseEntity<ProfileResponseDTO> createProfile(@Valid @RequestBody ProfileDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(dto));
    }

    /**
     * PUT /api/profile/{id} — atualização completa (todos os campos obrigatórios devem ser enviados).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProfileResponseDTO> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody ProfileDTO dto) {
        return ResponseEntity.ok(profileService.update(id, dto));
    }

    /**
     * PATCH /api/profile/{id} — atualização parcial (apenas os campos desejados).
     * Exemplo: { "city": "São Paulo", "linkedInUrl": "https://linkedin.com/in/novo" }
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ProfileResponseDTO> patchProfile(
            @PathVariable Long id,
            @Valid @RequestBody PatchProfileDTO dto) {
        return ResponseEntity.ok(profileService.partialUpdate(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        profileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}