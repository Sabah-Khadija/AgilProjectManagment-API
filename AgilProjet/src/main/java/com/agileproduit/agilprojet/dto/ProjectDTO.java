package com.agileproduit.agilprojet.dto;
import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProjectDTO {
        private Long id;

        @NotBlank(message = "Le nom du projet est obligatoire")
        private String name;

        private String description;

        @NotNull(message = "La date de début est obligatoire")
        @FutureOrPresent(message = "La date de début ne peut pas être dans le passé")
        private LocalDate startDate;

        @NotNull(message = "La date de fin est obligatoire")
        private LocalDate endDate;



}


