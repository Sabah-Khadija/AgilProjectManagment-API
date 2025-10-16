package com.agileproduit.agilprojet.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductBacklogDTO {

        private Long id;

        @NotBlank(message = "Le nom du backlog est obligatoire")
        private String name;

        private String description;

        private LocalDateTime createdAt;

        @NotNull(message = "Le backlog doit être lié à un projet")
        private Long projectId;



        private List<Long> epicIds;
    }


