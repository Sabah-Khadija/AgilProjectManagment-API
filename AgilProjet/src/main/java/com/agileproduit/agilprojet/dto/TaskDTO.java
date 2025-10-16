package com.agileproduit.agilprojet.dto;

import com.agileproduit.agilprojet.model.TaskStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private int priority;
    private Long sprintBacklogId;
}