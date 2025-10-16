package com.agileproduit.agilprojet.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.scheduling.config.Task;

import java.time.LocalDate;



@Entity
@Getter
@Setter
/* Génère un constructeur sans arguments*/
@NoArgsConstructor
/*Génère un constructeur avec tous les arguments.*/
@AllArgsConstructor
@Builder(toBuilder = true)

public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;


    private String description;
    private LocalDate startDate;
    private LocalDate endDate;

    //OneToOne
    @OneToOne(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductBacklog productBacklog;


}
