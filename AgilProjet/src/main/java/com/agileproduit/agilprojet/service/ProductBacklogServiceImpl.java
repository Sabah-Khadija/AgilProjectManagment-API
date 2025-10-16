package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.ProductBacklogDTO;
import com.agileproduit.agilprojet.model.ProductBacklog;
import com.agileproduit.agilprojet.model.Project;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import com.agileproduit.agilprojet.repository.ProjectRepository;
import com.agileproduit.agilprojet.exception.ProductBacklogExceptions; // Importation des exceptions
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository backlogRepository;
    private final ProjectRepository projectRepository;

    public ProductBacklogServiceImpl(ProductBacklogRepository backlogRepository, ProjectRepository projectRepository) {
        this.backlogRepository = backlogRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public List<ProductBacklogDTO> getAllBacklogs() {
        return backlogRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductBacklogDTO getBacklogById(Long id) {
        ProductBacklog productBacklog = backlogRepository.findById(id)
                .orElseThrow(() -> new ProductBacklogExceptions.ProductBacklogNotFoundException("ProductBacklog avec l'ID " + id + " non trouvé"));
        return convertToDTO(productBacklog);
    }

    @Override
    public ProductBacklogDTO createBacklog(ProductBacklogDTO backlogDTO) {
        // Vérifier si un backlog existe déjà avec ce nom (exemple de validation)
        if (backlogRepository.existsByName(backlogDTO.getName())) {
            throw new ProductBacklogExceptions.ProductBacklogAlreadyExistsException("Le ProductBacklog avec ce nom existe déjà");
        }

        Project project = projectRepository.findById(backlogDTO.getProjectId())
                .orElseThrow(() -> new ProductBacklogExceptions.InvalidProductBacklogException("Projet non trouvé pour le ProductBacklog"));

        ProductBacklog backlog = ProductBacklog.builder()
                .name(backlogDTO.getName())
                .description(backlogDTO.getDescription())
                .createdAt(backlogDTO.getCreatedAt())
                .project(project)
                .build();

        ProductBacklog savedBacklog = backlogRepository.save(backlog);
        return convertToDTO(savedBacklog);
    }

    @Override
    public ProductBacklogDTO updateBacklog(Long id, ProductBacklogDTO backlogDTO) {
        ProductBacklog backlog = backlogRepository.findById(id)
                .orElseThrow(() -> new ProductBacklogExceptions.ProductBacklogNotFoundException("Backlog avec l'ID " + id + " non trouvé"));

        Project project = projectRepository.findById(backlogDTO.getProjectId())
                .orElseThrow(() -> new ProductBacklogExceptions.InvalidProductBacklogException("Projet non trouvé pour la mise à jour du ProductBacklog"));

        backlog = backlog.toBuilder()
                .name(backlogDTO.getName())
                .description(backlogDTO.getDescription())
                .project(project)
                .build(); // Met à jour l'objet avec Builder

        ProductBacklog updatedBacklog = backlogRepository.save(backlog);
        return convertToDTO(updatedBacklog);
    }

    @Override
    public void deleteBacklog(Long id) {

        if (backlogRepository.existsById(id)) {
            backlogRepository.deleteById(id);
        } else {
            throw new RuntimeException("Task with id " + id + " not found");
        }
    }

    /**
     * Convertit un ProductBacklog en ProductBacklogDTO
     */
    private ProductBacklogDTO convertToDTO(ProductBacklog backlog) {
        return ProductBacklogDTO.builder()
                .id(backlog.getId())
                .name(backlog.getName())
                .description(backlog.getDescription())
                .createdAt(backlog.getCreatedAt())
                .projectId(backlog.getProject().getId())
                .build();
    }


    @Override
    public List<ProductBacklogDTO> getBacklogsByProjectName(String projectName) {
        if (!projectRepository.existsByName(projectName)) {
            throw new ProductBacklogExceptions.InvalidProductBacklogException("Projet introuvable avec Name : " + projectName);
        }

        return backlogRepository.findByProjectName(projectName).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }


    @Override
    public List<ProductBacklogDTO> searchBacklogsByName(String keyword) {
        return backlogRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }



}
