package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.SprintBacklogDTO;
import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.exception.SprintBacklogExceptions;
import com.agileproduit.agilprojet.exception.TaskExceptions;
import com.agileproduit.agilprojet.model.SprintBacklog;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.repository.SprintBacklogRepository;
import com.agileproduit.agilprojet.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SprintBacklogServiceImpl implements SprintBacklogService {
    private final SprintBacklogRepository sprintBacklogRepository;
    private final TaskRepository taskRepository;

    public SprintBacklogServiceImpl(SprintBacklogRepository sprintBacklogRepository, TaskRepository taskRepository) {
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.taskRepository = taskRepository;
    }

    // Convertir l'entité SprintBacklog en DTO
    private SprintBacklogDTO convertToDto(SprintBacklog sprintBacklog) {
        return SprintBacklogDTO.builder()
                .id(sprintBacklog.getId())
                .name(sprintBacklog.getName())
                .description(sprintBacklog.getDescription())
                .startDate(sprintBacklog.getStartDate())
                .endDate(sprintBacklog.getEndDate())
                .taskIds(sprintBacklog.getTasks() != null ?
                        sprintBacklog.getTasks().stream().map(task -> task.getId()).collect(Collectors.toList()) :
                        null)
                .build();
    }

    // Convertir DTO en entité SprintBacklog
    private SprintBacklog convertToEntity(SprintBacklogDTO sprintBacklogDTO) {
        SprintBacklog sprintBacklog = new SprintBacklog();
        sprintBacklog.setId(sprintBacklogDTO.getId());
        sprintBacklog.setName(sprintBacklogDTO.getName());
        sprintBacklog.setDescription(sprintBacklogDTO.getDescription());
        sprintBacklog.setStartDate(sprintBacklogDTO.getStartDate());
        sprintBacklog.setEndDate(sprintBacklogDTO.getEndDate());
        return sprintBacklog;
    }

    @Override
    public List<SprintBacklogDTO> getAllSprintBacklogs() {
        return sprintBacklogRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public SprintBacklogDTO getSprintBacklogById(Long id) {
        SprintBacklog sprintBacklog = sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new SprintBacklogExceptions.SprintBacklogNotFoundException("SprintBacklog non trouvé"));
        return convertToDto(sprintBacklog);
    }

    @Override
    @Transactional
    public SprintBacklogDTO createSprintBacklog(SprintBacklogDTO sprintBacklogDTO) {
        // Vérification si le SprintBacklog existe déjà par son nom
        if (sprintBacklogRepository.existsByName(sprintBacklogDTO.getName())) {
            throw new SprintBacklogExceptions.SprintBacklogAlreadyExistsException("Le SprintBacklog avec ce nom existe déjà.");
        }

        SprintBacklog sprintBacklog = convertToEntity(sprintBacklogDTO);
        SprintBacklog savedSprintBacklog = sprintBacklogRepository.save(sprintBacklog);
        return convertToDto(savedSprintBacklog);
    }

    @Override
    @Transactional
    public SprintBacklogDTO updateSprintBacklog(Long id, SprintBacklogDTO sprintBacklogDTO) {
        SprintBacklog sprintBacklog = sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new SprintBacklogExceptions.SprintBacklogNotFoundException("SprintBacklog non trouvé"));

        sprintBacklog.setName(sprintBacklogDTO.getName());
        sprintBacklog.setDescription(sprintBacklogDTO.getDescription());
        sprintBacklog.setStartDate(sprintBacklogDTO.getStartDate());
        sprintBacklog.setEndDate(sprintBacklogDTO.getEndDate());

        SprintBacklog updatedSprintBacklog = sprintBacklogRepository.save(sprintBacklog);
        return convertToDto(updatedSprintBacklog);
    }

    @Override
    @Transactional
    public void deleteSprintBacklog(Long id) {
        if (!sprintBacklogRepository.existsById(id)) {
            throw new SprintBacklogExceptions.SprintBacklogNotFoundException("SprintBacklog non trouvé");
        }
        sprintBacklogRepository.deleteById(id);
    }

  
    @Override
    public List<TaskDTO> getTasksBySprintBacklogId(Long sprintBacklogId) {
        SprintBacklog sprintBacklog = sprintBacklogRepository.findById(sprintBacklogId)
                .orElseThrow(() ->
                        new SprintBacklogExceptions.SprintBacklogNotFoundException("SprintBacklog non trouvé"));

        return sprintBacklog.getTasks().stream()
                .map(task -> TaskDTO.builder()
                        .id(task.getId())
                        .title(task.getTitle())
                        .description(task.getDescription())

                        .sprintBacklogId(sprintBacklogId) // ou task.getSprintBacklog().getId()
                        .build())
                .collect(Collectors.toList());
    }


}
