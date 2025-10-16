package com.agileproduit.agilprojet.serviceTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.model.SprintBacklog;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.model.TaskStatus;
import com.agileproduit.agilprojet.repository.SprintBacklogRepository;
import com.agileproduit.agilprojet.repository.TaskRepository;
import com.agileproduit.agilprojet.service.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private SprintBacklogRepository sprintBacklogRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task task;
    private TaskDTO taskDTO;
    private SprintBacklog sprintBacklog;

    @BeforeEach
    void setUp() {
        sprintBacklog = new SprintBacklog();
        sprintBacklog.setId(1L);

        task = Task.builder()
                .id(1L)
                .title("Tâche 1")
                .description("Description tâche 1")
                .status(TaskStatus.TODO)
                .priority(1)
                .sprintBacklog(sprintBacklog)
                .build();

        taskDTO = TaskDTO.builder()
                .id(1L)
                .title("Tâche 1")
                .description("Description tâche 1")
                .status(TaskStatus.TODO)
                .priority(1)
                .sprintBacklogId(1L)
                .build();
    }

    @Test
    void createTask_ShouldReturnTaskDTO_WhenSuccess() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintBacklog));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        TaskDTO result = taskService.createTask(taskDTO);

        // Assert
        assertNotNull(result);
        assertEquals(taskDTO.getTitle(), result.getTitle());
        assertEquals(taskDTO.getDescription(), result.getDescription());
        assertEquals(taskDTO.getStatus(), result.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void createTask_ShouldThrowException_WhenSprintBacklogNotFound() {
        // Arrange
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> taskService.createTask(taskDTO));
    }

    @Test
    void getTaskById_ShouldReturnTaskDTO_WhenTaskExists() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        // Act
        TaskDTO result = taskService.getTaskById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(task.getId(), result.getId());
        assertEquals(task.getStatus(), result.getStatus());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void getTaskById_ShouldReturnNull_WhenTaskNotExists() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        TaskDTO result = taskService.getTaskById(1L);

        // Assert
        assertNull(result);
    }

    @Test
    void getAllTasks_ShouldReturnTaskDTOList() {
        // Arrange
        Task task2 = Task.builder()
                .id(2L)
                .title("Tâche 2")
                .description("Description tâche 2")
                .status(TaskStatus.IN_PROGRESS)
                .priority(2)
                .sprintBacklog(sprintBacklog)
                .build();

        when(taskRepository.findAll()).thenReturn(Arrays.asList(task, task2));

        // Act
        List<TaskDTO> result = taskService.getAllTasks();

        // Assert
        assertEquals(2, result.size());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());
        assertEquals(TaskStatus.IN_PROGRESS, result.get(1).getStatus());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void updateTask_ShouldReturnUpdatedTaskDTO_WhenTaskExists() {
        // Arrange
        TaskDTO updatedDTO = TaskDTO.builder()
                .title("Tâche modifiée")
                .description("Description modifiée")
                .status(TaskStatus.COMPLETED)
                .priority(3)
                .sprintBacklogId(1L)
                .build();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintBacklog));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        TaskDTO result = taskService.updateTask(1L, updatedDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updatedDTO.getTitle(), result.getTitle());
        assertEquals(updatedDTO.getDescription(), result.getDescription());
        assertEquals(updatedDTO.getStatus(), result.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void updateTask_ShouldReturnNull_WhenTaskNotExists() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        TaskDTO result = taskService.updateTask(1L, taskDTO);

        // Assert
        assertNull(result);
    }

    @Test
    void deleteTask_ShouldDeleteTask_WhenTaskExists() {
        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(true);

        // Act
        taskService.deleteTask(1L);

        // Assert
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteTask_ShouldThrowException_WhenTaskNotExists() {
        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> taskService.deleteTask(1L));
        verify(taskRepository, never()).deleteById(1L);
    }

    @Test
    void createTask_ShouldSetDefaultStatus_WhenStatusNotProvided() {
        // Arrange
        TaskDTO noStatusDTO = TaskDTO.builder()
                .title("Tâche sans status")
                .description("Description")
                .priority(1)
                .sprintBacklogId(1L)
                .build();

        Task expectedTask = Task.builder()
                .title("Tâche sans status")
                .description("Description")
                .status(TaskStatus.TODO) // Default value
                .priority(1)
                .sprintBacklog(sprintBacklog)
                .build();

        when(sprintBacklogRepository.findById(1L)).thenReturn(Optional.of(sprintBacklog));
        when(taskRepository.save(any(Task.class))).thenReturn(expectedTask);

        // Act
        TaskDTO result = taskService.createTask(noStatusDTO);

        // Assert
        assertNotNull(result);
        assertEquals(TaskStatus.TODO, result.getStatus());
    }

    @Test
    void getTasksByStatus_ShouldReturnFilteredTasks() {
        // Arrange
        Task completedTask = Task.builder()
                .id(2L)
                .title("Tâche complétée")
                .description("Description")
                .status(TaskStatus.COMPLETED)
                .priority(2)
                .sprintBacklog(sprintBacklog)
                .build();

        when(taskRepository.findByStatus(TaskStatus.COMPLETED))
                .thenReturn(Collections.singletonList(completedTask));

        // Act
        List<TaskDTO> result = taskService.getTasksByStatus(TaskStatus.COMPLETED);

        // Assert
        assertEquals(1, result.size());
        assertEquals(TaskStatus.COMPLETED, result.get(0).getStatus());
        verify(taskRepository, times(1)).findByStatus(TaskStatus.COMPLETED);
    }

    @Test
    void getTasksByStatus_ShouldReturnEmptyList_WhenNoTasksWithStatus() {
        // Arrange
        when(taskRepository.findByStatus(TaskStatus.IN_PROGRESS))
                .thenReturn(Collections.emptyList());

        // Act
        List<TaskDTO> result = taskService.getTasksByStatus(TaskStatus.IN_PROGRESS);

        // Assert
        assertTrue(result.isEmpty());
        verify(taskRepository, times(1)).findByStatus(TaskStatus.IN_PROGRESS);
    }



    @Test
    void updateTask_ShouldNotUpdateSprintBacklog_WhenSprintBacklogIdNotProvided() {
        // Arrange
        Task existingTask = Task.builder()
                .id(1L)
                .title("Existing Task")
                .sprintBacklog(sprintBacklog)
                .build();

        TaskDTO updateDTO = TaskDTO.builder()
                .title("Updated Task")
                .build(); // No sprintBacklogId

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(existingTask);

        // Act
        TaskDTO result = taskService.updateTask(1L, updateDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getSprintBacklogId()); // Should keep original sprint
        verify(sprintBacklogRepository, never()).findById(any());
    }

    @Test
    void createTask_ShouldHandleNullSprintBacklogId() {
        // Arrange
        TaskDTO dto = TaskDTO.builder()
                .title("Task without sprint")
                .sprintBacklogId(null)
                .build();

        Task expectedTask = Task.builder()
                .title("Task without sprint")
                .sprintBacklog(null)
                .build();

        when(taskRepository.save(any(Task.class))).thenReturn(expectedTask);

        // Act
        TaskDTO result = taskService.createTask(dto);

        // Assert
        assertNotNull(result);
        assertNull(result.getSprintBacklogId());
        verify(sprintBacklogRepository, never()).findById(any());
    }

    @Test
    void getAllTasks_ShouldHandleEmptyList() {
        // Arrange
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<TaskDTO> result = taskService.getAllTasks();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(taskRepository).findAll();
    }
}