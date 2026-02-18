package com.jobmatch.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_experiences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkExperience {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String company;
    
    @Column(nullable = false, length = 200)
    private String position;
    
    @Column(nullable = false, length = 100)
    private String period;
    
    private String location;
    
    @ElementCollection
    @CollectionTable(name = "work_responsibilities", joinColumns = @JoinColumn(name = "experience_id"))
    @Column(name = "responsibility", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> responsibilities = new ArrayList<>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private Profile profile;
}
