package com.agileproduit.agilprojet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpicDTO {

    private Long id;

    @NotBlank(message = "Le titre de l'épic est obligatoire")
    private String title;

    private String description;

    @NotNull(message = "    L'épic doit être lié à un backlog produit")
    private Long productBacklogId;

    private List<Long> userStoryIds;
}
