package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.ProjectDTO;
import com.agileproduit.agilprojet.exception.ProjectExceptions;
import com.agileproduit.agilprojet.model.Project;
import com.agileproduit.agilprojet.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    @Autowired
    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // Convertir Project en DTO avec Builder
    private ProjectDTO convertToDTO(Project project) {
        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .build();
    }

    // Convertir DTO en Project avec Builder
    private Project convertToEntity(ProjectDTO dto) {
        return Project.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .build();
    }

    @Override
    @Transactional
    public ProjectDTO createProject(ProjectDTO projectDTO) {
        // Vérification si le projet existe déjà par le nom au lieu de l'ID
        if (projectRepository.existsByName(projectDTO.getName())) {
            throw new ProjectExceptions.ProjectAlreadyExistsException(
                    "Le projet avec le nom " + projectDTO.getName() + " existe déjà."
            );
        }

        // Validation des dates
        if (projectDTO.getStartDate().isAfter(projectDTO.getEndDate())) {
            throw new ProjectExceptions.InvalidProjectDateException(
                    "La date de début ne peut pas être après la date de fin."
            );
        }

        // Convertir et enregistrer l'entité
        Project project = convertToEntity(projectDTO);
        Project savedProject = projectRepository.save(project);

        return convertToDTO(savedProject);
    }


    @Override
    public ProjectDTO getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ProjectExceptions.ProjectNotFoundException("Projet introuvable avec l'ID : " + id));
    }

    @Override
    public List<ProjectDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectDTO updateProject(Long id, ProjectDTO projectDTO) {
        // Vérification si le projet existe
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectExceptions.ProjectNotFoundException("Projet introuvable avec l'ID : " + id));

        // Validation des dates
        if (projectDTO.getStartDate().isAfter(projectDTO.getEndDate())) {
            throw new ProjectExceptions.InvalidProjectDateException("La date de début ne peut pas être après la date de fin.");
        }

        // Mise à jour avec Builder
        project = project.toBuilder()
                .name(projectDTO.getName())
                .description(projectDTO.getDescription())
                .startDate(projectDTO.getStartDate())
                .endDate(projectDTO.getEndDate())
                .build();

        Project updatedProject = projectRepository.save(project);
        return convertToDTO(updatedProject);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ProjectExceptions.ProjectNotFoundException("Projet introuvable avec l'ID : " + id);
        }
        projectRepository.deleteById(id);
    }


@Override
public List<ProjectDTO> searchProjectsByName(String name) {
    return projectRepository.findByNameContainingIgnoreCase(name).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
}

    @Override
    public List<ProjectDTO> getProjectsBetweenDates(LocalDate start, LocalDate end) {
        return projectRepository.findByStartDateAfterAndEndDateBefore(start, end)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public long countAllProjects() {
        return projectRepository.count();
    }

}