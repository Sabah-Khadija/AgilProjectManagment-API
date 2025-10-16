package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.UserStoryDTO;
import com.agileproduit.agilprojet.model.*;
import com.agileproduit.agilprojet.repository.EpicRepository;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import com.agileproduit.agilprojet.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserStoryServiceImpl implements UserStoryService {
    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository backlogRepository;
    private final EpicRepository epicRepository;

    public UserStoryServiceImpl(UserStoryRepository userStoryRepository,
                                ProductBacklogRepository backlogRepository,
                                EpicRepository epicRepository) {
        this.userStoryRepository = userStoryRepository;
        this.backlogRepository = backlogRepository;
        this.epicRepository = epicRepository;
    }

    @Override
    public List<UserStoryDTO> getAllUserStories() {
        return userStoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserStoryDTO getUserStoryById(Long id) {
        UserStory userStory = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Story not found"));
        return convertToDTO(userStory);
    }

    @Override
    public UserStoryDTO createUserStory(UserStoryDTO userStoryDTO) {
        UserStory userStory = convertToEntity(userStoryDTO);


        // Epic est optionnel
        Epic epic = userStoryDTO.getEpicId() != null ?
                epicRepository.findById(userStoryDTO.getEpicId())
                        .orElseThrow(() -> new RuntimeException("Epic not found")) :
                null;

        userStory = userStory.toBuilder()
                .epic(epic)
                .build();

        UserStory savedUserStory = userStoryRepository.save(userStory);
        return convertToDTO(savedUserStory);
    }

    @Override
    public UserStoryDTO updateUserStory(Long id, UserStoryDTO updatedUserStoryDTO) {
        UserStory userStory = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Story not found"));

        UserStory.UserStoryBuilder builder = userStory.toBuilder()
                .title(updatedUserStoryDTO.getTitle())
                .role(updatedUserStoryDTO.getRole())
                .objectif(updatedUserStoryDTO.getObjectif())
                .benefice(updatedUserStoryDTO.getBenefice())
                .priority(updatedUserStoryDTO.getPriority())
                .status(updatedUserStoryDTO.getStatus());



        // Mise à jour de l'Epic (optionnel)
        if (updatedUserStoryDTO.getEpicId() != null) {
            Epic epic = epicRepository.findById(updatedUserStoryDTO.getEpicId())
                    .orElseThrow(() -> new RuntimeException("Epic not found"));
            builder.epic(epic);
        } else {
            builder.epic(null);
        }

        UserStory updatedUserStory = builder.build();
        updatedUserStory = userStoryRepository.save(updatedUserStory);
        return convertToDTO(updatedUserStory);
    }

    @Override
    public void deleteUserStory(Long id) {
        if (!userStoryRepository.existsById(id)) {
            throw new RuntimeException("User Story not found");
        }
        userStoryRepository.deleteById(id);
    }

    @Override
    public List<UserStoryDTO> getUserStoriesByRole(String role) {
        try {
            Role roleEnum = Role.fromString(role);
            return userStoryRepository.findByRole(roleEnum).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role: " + role);
        }
    }

    private UserStoryDTO convertToDTO(UserStory userStory) {
        return UserStoryDTO.builder()
                .id(userStory.getId())
                .title(userStory.getTitle())
                .role(userStory.getRole())
                .objectif(userStory.getObjectif())
                .benefice(userStory.getBenefice())
                .priority(userStory.getPriority())
                .status(userStory.getStatus())
                .epicId(userStory.getEpic() != null ? userStory.getEpic().getId() : null)
                .description(userStory.getDescription())
                .build();
    }

    private UserStory convertToEntity(UserStoryDTO userStoryDTO) {
        return UserStory.builder()
                .title(userStoryDTO.getTitle())
                .role(userStoryDTO.getRole())
                .objectif(userStoryDTO.getObjectif())
                .benefice(userStoryDTO.getBenefice())
                .priority(userStoryDTO.getPriority())
                .status(userStoryDTO.getStatus())
                .build();
    }
    @Override
    public List<UserStoryDTO> getUserStoriesByStatus(Status status) {
        return userStoryRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }




    @Override
    public List<UserStoryDTO> getUserStoriesByEpic(Long epicId) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException("Epic not found"));

        return userStoryRepository.findByEpic(epic).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }



    @Override
    public List<UserStoryDTO> searchUserStoriesByTitle(String keyword) {
        return userStoryRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void updateUserStoryStatus(Long id, Status newStatus) {
        UserStory userStory = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Story not found"));

        userStory = userStory.toBuilder()
                .status(newStatus)
                .build();

        userStoryRepository.save(userStory);
    }

        @Override
    public long countUserStoriesByStatus(Status status) {
        return userStoryRepository.countByStatus(status);
    }
}