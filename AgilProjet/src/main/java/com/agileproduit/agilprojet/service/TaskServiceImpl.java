package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.model.SprintBacklog;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.model.TaskStatus;
import com.agileproduit.agilprojet.repository.SprintBacklogRepository;
import com.agileproduit.agilprojet.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final SprintBacklogRepository sprintBacklogRepository;

    public TaskServiceImpl(TaskRepository taskRepository, SprintBacklogRepository sprintBacklogRepository) {
        this.taskRepository = taskRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
    }

    private TaskDTO convertToDto(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .sprintBacklogId(task.getSprintBacklog() != null ? task.getSprintBacklog().getId() : null)
                .build();
    }

    private Task convertToEntity(TaskDTO taskDTO) {
        return Task.builder()
                .id(taskDTO.getId())
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .status(taskDTO.getStatus() != null ? taskDTO.getStatus() : TaskStatus.TODO) // Valeur par défaut
                .priority(taskDTO.getPriority())
                .sprintBacklog(taskDTO.getSprintBacklogId() != null ?
                        sprintBacklogRepository.findById(taskDTO.getSprintBacklogId()).orElse(null) : null)
                .build();
    }

    public TaskDTO createTask(TaskDTO taskDTO) {
        Task task = convertToEntity(taskDTO);
        Task savedTask = taskRepository.save(task);
        return convertToDto(savedTask);
    }

    public TaskDTO getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(this::convertToDto)
                .orElse(null);
    }

    public List<TaskDTO> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TaskDTO updateTask(Long id, TaskDTO taskDTO) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    existingTask.setTitle(taskDTO.getTitle());
                    existingTask.setDescription(taskDTO.getDescription());
                    existingTask.setStatus(taskDTO.getStatus());
                    existingTask.setPriority(taskDTO.getPriority());

                    if (taskDTO.getSprintBacklogId() != null) {
                        SprintBacklog sprintBacklog = sprintBacklogRepository.findById(taskDTO.getSprintBacklogId())
                                .orElseThrow(() -> new RuntimeException("SprintBacklog not found"));
                        existingTask.setSprintBacklog(sprintBacklog);
                    }

                    Task updatedTask = taskRepository.save(existingTask);
                    return convertToDto(updatedTask);
                })
                .orElse(null);
    }

    @Override
    public void deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
        } else {
            throw new RuntimeException("Task with id " + id + " not found");
        }
    }

    @Override
    public List<TaskDTO> getTasksByStatus(TaskStatus status) {
        List<Task> tasks = taskRepository.findByStatus(status);
        return tasks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

}