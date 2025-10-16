package com.agileproduit.agilprojet.dto;

import com.agileproduit.agilprojet.model.Role;
import com.agileproduit.agilprojet.model.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStoryDTO {
    private Long id;

    @NotBlank(message = "Le titre de la User Story est obligatoire")
    private String title;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role;

    @NotBlank(message = "L'objectif est obligatoire")
    private String objectif;

    @NotBlank(message = "Le bénéfice est obligatoire")
    private String benefice;

    @Min(value = 1, message = "La priorité doit être au moins 1")
    private int priority;

    @NotNull(message = "Le statut est obligatoire")
    private Status status;


    private Long epicId;

    private String description;
}