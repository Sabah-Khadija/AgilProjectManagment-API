package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.model.TaskStatus;

import java.util.List;

public interface TaskService {
    TaskDTO createTask(TaskDTO taskDTO);
    TaskDTO getTaskById(Long id);
    List<TaskDTO> getAllTasks();
    TaskDTO updateTask(Long id, TaskDTO taskDTO);
    void deleteTask(Long id);
    List<TaskDTO> getTasksByStatus(TaskStatus status);

}