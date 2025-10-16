package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.SprintBacklogDTO;
import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.model.Task;

import java.util.List;

public interface SprintBacklogService {
    List<SprintBacklogDTO> getAllSprintBacklogs();
    SprintBacklogDTO getSprintBacklogById(Long id);
    SprintBacklogDTO createSprintBacklog(SprintBacklogDTO sprintBacklogDTO);
    SprintBacklogDTO updateSprintBacklog(Long id, SprintBacklogDTO sprintBacklogDTO);
    void deleteSprintBacklog(Long id);


     List<TaskDTO> getTasksBySprintBacklogId(Long sprintBacklogId) ;
    }