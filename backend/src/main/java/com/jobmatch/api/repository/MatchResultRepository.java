package com.jobmatch.api.repository;

import com.jobmatch.api.model.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    
    @Query("SELECT m FROM MatchResult m LEFT JOIN FETCH m.profile LEFT JOIN FETCH m.job WHERE m.profile.id = :profileId ORDER BY m.analyzedAt DESC")
    List<MatchResult> findByProfileIdOrderByAnalyzedAtDesc(Long profileId);
    
    @Query("SELECT m FROM MatchResult m LEFT JOIN FETCH m.profile LEFT JOIN FETCH m.job WHERE m.id = :id")
    Optional<MatchResult> findByIdWithDetails(Long id);
}
