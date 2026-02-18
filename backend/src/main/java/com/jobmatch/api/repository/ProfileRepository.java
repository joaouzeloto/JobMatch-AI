package com.jobmatch.api.repository;

import com.jobmatch.api.model.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    // CORRIGIDO: Busca o Profile em múltiplas queries para evitar MultipleBagFetchException
    // A implementação está no ProfileService

    @Query("SELECT DISTINCT p FROM Profile p LEFT JOIN FETCH p.technicalSkills WHERE p.id = :id")
    Optional<Profile> findByIdWithSkills(Long id);

    @Query("SELECT DISTINCT p FROM Profile p LEFT JOIN FETCH p.workExperiences WHERE p.id = :id")
    Optional<Profile> findByIdWithWorkExperiences(Long id);

    @Query("SELECT DISTINCT p FROM Profile p LEFT JOIN FETCH p.projects WHERE p.id = :id")
    Optional<Profile> findByIdWithProjects(Long id);

    Optional<Profile> findByEmail(String email);

    boolean existsByEmail(String email);
}