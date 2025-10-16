package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.EpicDTO;
import com.agileproduit.agilprojet.exception.EpicExceptions;
import com.agileproduit.agilprojet.model.Epic;
import com.agileproduit.agilprojet.model.ProductBacklog;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.repository.EpicRepository;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EpicServiceImpl implements EpicService {
    private final EpicRepository epicRepository;
    private final ProductBacklogRepository backlogRepository;

    public EpicServiceImpl(EpicRepository epicRepository, ProductBacklogRepository backlogRepository) {
        this.epicRepository = epicRepository;
        this.backlogRepository = backlogRepository;
    }

    @Override
    public List<EpicDTO> getAllEpics() {
        return epicRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EpicDTO getEpicById(Long id) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new EpicExceptions.EpicNotFoundException("Epic non trouvé avec l'id : " + id));
        return convertToDTO(epic);
    }

    @Override
    public EpicDTO createEpic(EpicDTO epicDTO) {
        ProductBacklog productBacklog = backlogRepository.findById(epicDTO.getProductBacklogId())
                .orElseThrow(() -> new EpicExceptions.ProductBacklogNotFoundException("Product Backlog non trouvé pour l'ID : " + epicDTO.getProductBacklogId()));

        // Utilisation du Builder pour créer l'objet Epic
        Epic epic = Epic.builder()
                .title(epicDTO.getTitle())
                .description(epicDTO.getDescription())
                .productBacklog(epicDTO.getProductBacklogId() != null ?
                        backlogRepository.findById(epicDTO.getProductBacklogId()).orElse(null) : null)
                .build();




        return convertToDTO(epicRepository.save(epic));
    }

    @Override
    public EpicDTO updateEpic(Long id, EpicDTO epicDTO) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new EpicExceptions.EpicNotFoundException("Epic non trouvé avec l'id : " + id));

        // Mise à jour avec Builder
        epic = epic.toBuilder()
                .title(epicDTO.getTitle())
                .description(epicDTO.getDescription())
                .build();

        return convertToDTO(epicRepository.save(epic));
    }

    @Override
    public void deleteEpic(Long id) {
        if (!epicRepository.existsById(id)) {
            throw new EpicExceptions.EpicNotFoundException("Epic non trouvé avec l'id : " + id);
        }
        epicRepository.deleteById(id);
    }

    // Méthode pour convertir un Epic en EpicDTO
    private EpicDTO convertToDTO(Epic epic) {
        return EpicDTO.builder()
                .id(epic.getId())
                .title(epic.getTitle())
                .description(epic.getDescription())
                .productBacklogId(epic.getProductBacklog().getId())
                .build();
    }

    @Override
    public List<EpicDTO> getEpicsByProductBacklogId(Long backlogId) {
        if (!backlogRepository.existsById(backlogId)) {
            throw new EpicExceptions.ProductBacklogNotFoundException("Product Backlog non trouvé avec l'id : " + backlogId);
        }

        return epicRepository.findAll().stream()
                .filter(epic -> epic.getProductBacklog().getId().equals(backlogId))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EpicDTO> searchEpicsByKeyword(String keyword) {
        return epicRepository.findAll().stream()
                .filter(epic -> epic.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || (epic.getDescription() != null &&
                        epic.getDescription().toLowerCase().contains(keyword.toLowerCase())))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

}
