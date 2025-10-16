package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.UserStoryDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import com.agileproduit.agilprojet.model.Status;

public interface UserStoryService {

    List<UserStoryDTO> getAllUserStories();

    UserStoryDTO getUserStoryById(@NotNull Long id);

    UserStoryDTO createUserStory(@Valid @NotNull UserStoryDTO userStoryDTO);

    UserStoryDTO updateUserStory(@NotNull Long id, @Valid @NotNull UserStoryDTO updatedUserStoryDTO);

    void deleteUserStory(@NotNull Long id);

    List<UserStoryDTO> getUserStoriesByRole(@NotBlank String role);

    List<UserStoryDTO> getUserStoriesByStatus(Status status);
    List<UserStoryDTO> getUserStoriesByEpic(Long epicId);
    List<UserStoryDTO> searchUserStoriesByTitle(String keyword);
    void updateUserStoryStatus(Long id, Status newStatus);

    long countUserStoriesByStatus(Status status);

}
