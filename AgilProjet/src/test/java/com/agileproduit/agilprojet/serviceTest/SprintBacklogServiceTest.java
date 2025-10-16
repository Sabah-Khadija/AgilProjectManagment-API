package com.agileproduit.agilprojet.serviceTest;

import com.agileproduit.agilprojet.dto.SprintBacklogDTO;
import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.exception.SprintBacklogExceptions;
import com.agileproduit.agilprojet.model.SprintBacklog;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.repository.SprintBacklogRepository;
import com.agileproduit.agilprojet.service.SprintBacklogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintBacklogServiceTest {

    @Mock
    private SprintBacklogRepository sprintBacklogRepository;

    @InjectMocks
    private SprintBacklogServiceImpl sprintBacklogService;

    private SprintBacklog sprintBacklog;
    private SprintBacklogDTO sprintBacklogDTO;

    @BeforeEach
    void setUp() {
        sprintBacklog = SprintBacklog.builder()
                .id(1L)
                .name("Sprint 1")
                .description("Premier sprint")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(14))
                .build();

        sprintBacklogDTO = SprintBacklogDTO.builder()
                .id(1L)
                .name("Sprint 1")
                .description("Premier sprint")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(14))
                .build();
    }

    @Test
    void getAllSprintBacklogs_ShouldReturnListOfDTOs() {
        // Arrange
        when(sprintBacklogRepository.findAll()).thenReturn(Arrays.asList(sprintBacklog));

        // Act
        List<SprintBacklogDTO> result = sprintBacklogService.getAllSprintBacklogs();

        // Assert
        assertEquals(1, result.size());
        assertEquals(sprintBacklogDTO.getId(), result.get(0).getId());
        assertEquals(sprintBacklogDTO.getName(), result.get(0).getName());
        verify(sprintBacklogRepository, times(1)).findAll();
    }

    @Test
    void getSprintBacklogById_WhenExists_ShouldReturnDTO() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintBacklog));

        // Act
        SprintBacklogDTO result = sprintBacklogService.getSprintBacklogById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(sprintBacklogDTO.getId(), result.getId());
        assertEquals(sprintBacklogDTO.getName(), result.getName());
        verify(sprintBacklogRepository, times(1)).findById(1L);
    }

    @Test
    void getSprintBacklogById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> sprintBacklogService.getSprintBacklogById(1L));
        verify(sprintBacklogRepository, times(1)).findById(1L);
    }

    @Test
    void createSprintBacklog_ShouldReturnSavedDTO() {
        // Arrange
        when(sprintBacklogRepository.save(any(SprintBacklog.class))).thenReturn(sprintBacklog);

        // Act
        SprintBacklogDTO result = sprintBacklogService.createSprintBacklog(sprintBacklogDTO);

        // Assert
        assertNotNull(result);
        assertEquals(sprintBacklogDTO.getId(), result.getId());
        assertEquals(sprintBacklogDTO.getName(), result.getName());
        verify(sprintBacklogRepository, times(1)).save(any(SprintBacklog.class));
    }

    @Test
    void updateSprintBacklog_WhenExists_ShouldReturnUpdatedDTO() {
        // Arrange
        SprintBacklogDTO updatedDTO = SprintBacklogDTO.builder()
                .name("Sprint 1 Updated")
                .description("Description updated")
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(15))
                .build();

        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintBacklog));
        when(sprintBacklogRepository.save(any(SprintBacklog.class))).thenReturn(sprintBacklog);

        // Act
        SprintBacklogDTO result = sprintBacklogService.updateSprintBacklog(1L, updatedDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Sprint 1 Updated", result.getName());
        assertEquals("Description updated", result.getDescription());
        verify(sprintBacklogRepository, times(1)).findById(1L);
        verify(sprintBacklogRepository, times(1)).save(any(SprintBacklog.class));
    }

    @Test
    void updateSprintBacklog_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SprintBacklogExceptions.SprintBacklogNotFoundException.class, () -> sprintBacklogService.updateSprintBacklog(1L, sprintBacklogDTO));

        verify(sprintBacklogRepository, times(1)).findById(1L);
        verify(sprintBacklogRepository, never()).save(any());
    }

    @Test
    void deleteSprintBacklog_WhenExists_ShouldCallDelete() {
        // Arrange
        when(sprintBacklogRepository.existsById(1L)).thenReturn(true);

        // Act
        sprintBacklogService.deleteSprintBacklog(1L);

        // Assert
        verify(sprintBacklogRepository, times(1)).existsById(1L);
        verify(sprintBacklogRepository, times(1)).deleteById(1L);
    }



    @Test
    void createSprintBacklog_WhenNameExists_ShouldThrowException() {
        // Arrange
        when(sprintBacklogRepository.existsByName(sprintBacklogDTO.getName())).thenReturn(true);

        // Act & Assert
        assertThrows(SprintBacklogExceptions.SprintBacklogAlreadyExistsException.class,
                () -> sprintBacklogService.createSprintBacklog(sprintBacklogDTO));

        verify(sprintBacklogRepository).existsByName(sprintBacklogDTO.getName());
        verify(sprintBacklogRepository, never()).save(any());
    }

    @Test
    void getTasksBySprintBacklogId_WhenSprintExistsWithTasks_ShouldReturnTaskDTOs() {
        // Arrange
        SprintBacklog sprintWithTasks = SprintBacklog.builder()
                .id(1L)
                .name("Sprint with tasks")
                .build();

        Task task1 = Task.builder()
                .id(1L)
                .title("Task 1")
                .description("Description 1")
                .sprintBacklog(sprintWithTasks)
                .build();

        Task task2 = Task.builder()
                .id(2L)
                .title("Task 2")
                .description("Description 2")
                .sprintBacklog(sprintWithTasks)
                .build();

        sprintWithTasks.setTasks(Arrays.asList(task1, task2));

        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintWithTasks));

        // Act
        List<TaskDTO> result = sprintBacklogService.getTasksBySprintBacklogId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        TaskDTO firstTask = result.get(0);
        assertEquals(task1.getId(), firstTask.getId());
        assertEquals(task1.getTitle(), firstTask.getTitle());
        assertEquals(1L, firstTask.getSprintBacklogId());

        TaskDTO secondTask = result.get(1);
        assertEquals(task2.getId(), secondTask.getId());
        assertEquals(task2.getTitle(), secondTask.getTitle());
        assertEquals(1L, secondTask.getSprintBacklogId());

        verify(sprintBacklogRepository).findById(1L);
    }


    @Test
    void getTasksBySprintBacklogId_WhenSprintNotExists_ShouldThrowException() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SprintBacklogExceptions.SprintBacklogNotFoundException.class,
                () -> sprintBacklogService.getTasksBySprintBacklogId(1L));

        verify(sprintBacklogRepository).findById(1L);
    }



}