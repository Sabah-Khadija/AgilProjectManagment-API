package com.agileproduit.agilprojet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserStory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Role role; // Who

    @NotBlank
    private String objectif; // What

    @NotBlank
    private String benefice; // Why

    @Min(1)
    private int priority;

    @Enumerated(EnumType.STRING)
    @NotNull
    private Status status;

    @ManyToOne
    @JoinColumn(name = "epic_id")
    private Epic epic;



    private String description;

    @PrePersist
    @PreUpdate
    public void generateDescription() {
        this.description = "En tant que " + role + ", je veux " + objectif + " afin de " + benefice + ".";
    }
}