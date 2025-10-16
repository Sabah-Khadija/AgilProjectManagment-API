package com.agileproduit.agilprojet.serviceTest;

import com.agileproduit.agilprojet.dto.UserStoryDTO;
import com.agileproduit.agilprojet.model.*;
import com.agileproduit.agilprojet.repository.EpicRepository;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import com.agileproduit.agilprojet.repository.UserStoryRepository;
import com.agileproduit.agilprojet.service.UserStoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserStoryServiceTest {

    @Mock
    private UserStoryRepository userStoryRepository;

    @Mock
    private ProductBacklogRepository backlogRepository;

    @Mock
    private EpicRepository epicRepository;

    @InjectMocks
    private UserStoryServiceImpl userStoryService;

    private UserStory userStory;
    private UserStoryDTO userStoryDTO;
    private ProductBacklog productBacklog;
    private Epic epic;

    @BeforeEach
    void setUp() {
        productBacklog = ProductBacklog.builder().id(1L).build();
        epic = Epic.builder().id(1L).build();

        userStory = UserStory.builder()
                .id(1L)
                .title("Test Story")
                .role(Role.DEVELOPER)
                .objectif("Test Objectif")
                .benefice("Test Bénéfice")
                .priority(1)
                .status(Status.A_FAIRE)
                .epic(epic)
                .description("Description générée automatiquement")
                .build();

        userStoryDTO = UserStoryDTO.builder()
                .id(1L)
                .title("Test Story DTO")
                .role(Role.DEVELOPER)
                .objectif("Test Objectif DTO")
                .benefice("Test Bénéfice DTO")
                .priority(1)
                .status(Status.A_FAIRE)
                .epicId(1L)
                .description("Description générée automatiquement")
                .build();
    }

    @Test
    void getAllUserStories_ShouldReturnList() {
        when(userStoryRepository.findAll()).thenReturn(List.of(userStory));

        List<UserStoryDTO> result = userStoryService.getAllUserStories();

        assertEquals(1, result.size());
        assertEquals(userStory.getTitle(), result.get(0).getTitle());
        assertEquals(userStory.getStatus(), result.get(0).getStatus());
        verify(userStoryRepository, times(1)).findAll();
    }

    @Test
    void getUserStoryById_WhenExists_ShouldReturnUserStory() {
        when(userStoryRepository.findById(1L)).thenReturn(Optional.of(userStory));

        UserStoryDTO result = userStoryService.getUserStoryById(1L);

        assertNotNull(result);
        assertEquals(userStory.getTitle(), result.getTitle());
        assertEquals(userStory.getStatus(), result.getStatus());
        verify(userStoryRepository, times(1)).findById(1L);
    }

    @Test
    void getUserStoryById_WhenNotExists_ShouldThrowException() {
        when(userStoryRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> userStoryService.getUserStoryById(1L));

        assertEquals("User Story not found", exception.getMessage());
        verify(userStoryRepository, times(1)).findById(1L);
    }




    @Test
    void updateUserStory_WhenNotExists_ShouldThrowException() {
        when(userStoryRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> userStoryService.updateUserStory(1L, userStoryDTO));

        assertEquals("User Story not found", exception.getMessage());
        verify(userStoryRepository, times(1)).findById(1L);
    }


    @Test
    void deleteUserStory_WhenExists_ShouldDeleteSuccessfully() {
        when(userStoryRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userStoryRepository).deleteById(1L);

        assertDoesNotThrow(() -> userStoryService.deleteUserStory(1L));

        verify(userStoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteUserStory_WhenNotExists_ShouldThrowException() {
        when(userStoryRepository.existsById(1L)).thenReturn(false);

        Exception exception = assertThrows(RuntimeException.class, () -> userStoryService.deleteUserStory(1L));

        assertEquals("User Story not found", exception.getMessage());
        verify(userStoryRepository, times(1)).existsById(1L);
    }

    @Test
    void getUserStoriesByRole_WhenValidRole_ShouldReturnList() {
        when(userStoryRepository.findByRole(Role.DEVELOPER)).thenReturn(List.of(userStory));

        List<UserStoryDTO> result = userStoryService.getUserStoriesByRole("DEVELOPER");

        assertEquals(1, result.size());
        assertEquals(userStory.getTitle(), result.get(0).getTitle());
        assertEquals(userStory.getStatus(), result.get(0).getStatus());
        verify(userStoryRepository, times(1)).findByRole(Role.DEVELOPER);
    }

    @Test
    void getUserStoriesByRole_WhenInvalidRole_ShouldThrowException() {
        Exception exception = assertThrows(RuntimeException.class,
                () -> userStoryService.getUserStoriesByRole("INVALID_ROLE"));

        assertTrue(exception.getMessage().contains("Invalid role: INVALID_ROLE"));
    }



    @Test
    void getUserStoriesByStatus_ShouldReturnList() {
        when(userStoryRepository.findByStatus(Status.A_FAIRE)).thenReturn(List.of(userStory));

        List<UserStoryDTO> result = userStoryService.getUserStoriesByStatus(Status.A_FAIRE);

        assertEquals(1, result.size());
        assertEquals(userStory.getTitle(), result.get(0).getTitle());
        verify(userStoryRepository, times(1)).findByStatus(Status.A_FAIRE);
    }

    @Test
    void getUserStoriesByEpic_ShouldReturnList() {
        when(epicRepository.findById(1L)).thenReturn(Optional.of(epic));
        when(userStoryRepository.findByEpic(epic)).thenReturn(List.of(userStory));

        List<UserStoryDTO> result = userStoryService.getUserStoriesByEpic(1L);

        assertEquals(1, result.size());
        assertEquals(userStory.getTitle(), result.get(0).getTitle());
        verify(epicRepository, times(1)).findById(1L);
        verify(userStoryRepository, times(1)).findByEpic(epic);
    }

    @Test
    void getUserStoriesByEpic_WhenEpicNotExists_ShouldThrowException() {
        when(epicRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class,
                () -> userStoryService.getUserStoriesByEpic(1L));

        assertEquals("Epic not found", exception.getMessage());
        verify(epicRepository, times(1)).findById(1L);
    }

    @Test
    void searchUserStoriesByTitle_ShouldReturnList() {
        when(userStoryRepository.findByTitleContainingIgnoreCase("test")).thenReturn(List.of(userStory));

        List<UserStoryDTO> result = userStoryService.searchUserStoriesByTitle("test");

        assertEquals(1, result.size());
        assertEquals(userStory.getTitle(), result.get(0).getTitle());
        verify(userStoryRepository, times(1)).findByTitleContainingIgnoreCase("test");
    }

    @Test
    void updateUserStoryStatus_ShouldUpdateStatus() {
        when(userStoryRepository.findById(1L)).thenReturn(Optional.of(userStory));
        when(userStoryRepository.save(any(UserStory.class))).thenReturn(userStory);

        assertDoesNotThrow(() -> userStoryService.updateUserStoryStatus(1L, Status.EN_COURS));

        verify(userStoryRepository, times(1)).findById(1L);
        verify(userStoryRepository, times(1)).save(any(UserStory.class));
    }

    @Test
    void updateUserStoryStatus_WhenUserStoryNotExists_ShouldThrowException() {
        when(userStoryRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class,
                () -> userStoryService.updateUserStoryStatus(1L, Status.EN_COURS));

        assertEquals("User Story not found", exception.getMessage());
        verify(userStoryRepository, times(1)).findById(1L);
    }

    @Test
    void countUserStoriesByStatus_ShouldReturnCount() {
        when(userStoryRepository.countByStatus(Status.A_FAIRE)).thenReturn(5L);

        long result = userStoryService.countUserStoriesByStatus(Status.A_FAIRE);

        assertEquals(5L, result);
        verify(userStoryRepository, times(1)).countByStatus(Status.A_FAIRE);
    }

    @Test
    void createUserStory_WithoutEpic_ShouldCreateSuccessfully() {
        userStoryDTO.setEpicId(null);
        UserStory userStoryWithoutEpic = userStory.toBuilder().epic(null).build();

        when(userStoryRepository.save(any(UserStory.class))).thenReturn(userStoryWithoutEpic);

        UserStoryDTO result = userStoryService.createUserStory(userStoryDTO);

        assertNotNull(result);
        assertNull(result.getEpicId());
        verify(userStoryRepository, times(1)).save(any(UserStory.class));
    }

    @Test
    void updateUserStory_WithoutEpic_ShouldUpdateSuccessfully() {
        userStoryDTO.setEpicId(null);
        when(userStoryRepository.findById(1L)).thenReturn(Optional.of(userStory));
        when(userStoryRepository.save(any(UserStory.class))).thenReturn(userStory);

        UserStoryDTO result = userStoryService.updateUserStory(1L, userStoryDTO);

        assertNotNull(result);
        verify(userStoryRepository, times(1)).save(any(UserStory.class));
    }

}