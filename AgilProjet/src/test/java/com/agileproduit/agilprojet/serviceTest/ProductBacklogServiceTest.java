package com.agileproduit.agilprojet.serviceTest;

import com.agileproduit.agilprojet.dto.ProductBacklogDTO;
import com.agileproduit.agilprojet.model.ProductBacklog;
import com.agileproduit.agilprojet.model.Project;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import com.agileproduit.agilprojet.repository.ProjectRepository;
import com.agileproduit.agilprojet.service.ProductBacklogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductBacklogServiceTest {

    @Mock
    private ProductBacklogRepository backlogRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProductBacklogServiceImpl backlogService;

    private ProductBacklog backlog;
    private ProductBacklogDTO backlogDTO;
    private Project project;

    @BeforeEach
    void setUp() {
        project = Project.builder()
                .id(1L)
                .name("Test Project")
                .build();

        backlog = ProductBacklog.builder()
                .id(1L)
                .name("Test Backlog")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .project(project)
                .build();

        backlogDTO = ProductBacklogDTO.builder()
                .id(1L)
                .name("Test Backlog DTO")
                .description("Test Description DTO")
                .createdAt(LocalDateTime.now())
                .projectId(1L)
                .build();
    }

    @Test
    void getAllBacklogs_ShouldReturnListOfBacklogDTOs() {
        // Arrange
        when(backlogRepository.findAll()).thenReturn(Arrays.asList(backlog));

        // Act
        List<ProductBacklogDTO> result = backlogService.getAllBacklogs();

        // Assert
        assertEquals(1, result.size());
        assertEquals(backlog.getName(), result.get(0).getName());
        verify(backlogRepository, times(1)).findAll();
    }

    @Test
    void getBacklogById_WhenBacklogExists_ShouldReturnBacklogDTO() {
        // Arrange
        when(backlogRepository.findById(1L)).thenReturn(Optional.of(backlog));

        // Act
        ProductBacklogDTO result = backlogService.getBacklogById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(backlog.getId(), result.getId());
        verify(backlogRepository, times(1)).findById(1L);
    }

    @Test
    void getBacklogById_WhenBacklogNotExists_ShouldThrowException() {
        // Arrange
        when(backlogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> backlogService.getBacklogById(1L));
        verify(backlogRepository, times(1)).findById(1L);
    }

    @Test
    void createBacklog_WhenProjectExists_ShouldReturnCreatedBacklogDTO() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(backlogRepository.save(any(ProductBacklog.class))).thenReturn(backlog);

        // Act
        ProductBacklogDTO result = backlogService.createBacklog(backlogDTO);

        // Assert
        assertNotNull(result);
        assertEquals(backlog.getId(), result.getId());
        verify(projectRepository, times(1)).findById(1L);
        verify(backlogRepository, times(1)).save(any(ProductBacklog.class));
    }

    @Test
    void createBacklog_WhenProjectNotExists_ShouldThrowException() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> backlogService.createBacklog(backlogDTO));
        verify(projectRepository, times(1)).findById(1L);
        verify(backlogRepository, never()).save(any());
    }

    @Test
    void updateBacklog_WhenBacklogAndProjectExist_ShouldReturnUpdatedBacklogDTO() {
        // Arrange
        ProductBacklog updatedBacklog = backlog.toBuilder()
                .name("Updated Name")
                .description("Updated Description")
                .build();

        when(backlogRepository.findById(1L)).thenReturn(Optional.of(backlog));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(backlogRepository.save(any(ProductBacklog.class))).thenReturn(updatedBacklog);

        // Act
        ProductBacklogDTO result = backlogService.updateBacklog(1L, backlogDTO);


        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(backlogRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).findById(1L);
        verify(backlogRepository, times(1)).save(any(ProductBacklog.class));
    }

    @Test
    void updateBacklog_WhenBacklogNotExists_ShouldThrowException() {
        // Arrange
        when(backlogRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> backlogService.updateBacklog(1L, backlogDTO));
        verify(backlogRepository, times(1)).findById(1L);
        verify(projectRepository, never()).findById(any());
        verify(backlogRepository, never()).save(any());
    }

    @Test
    void updateBacklog_WhenProjectNotExists_ShouldThrowException() {
        // Arrange
        when(backlogRepository.findById(1L)).thenReturn(Optional.of(backlog));
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> backlogService.updateBacklog(1L, backlogDTO));
        verify(backlogRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).findById(1L);
        verify(backlogRepository, never()).save(any());
    }

    @Test
    void deleteBacklog_WhenBacklogExists_ShouldDeleteBacklog() {
        // Arrange
        when(backlogRepository.existsById(1L)).thenReturn(true);

        // Act
        backlogService.deleteBacklog(1L);

        // Assert
        verify(backlogRepository, times(1)).existsById(1L);
        verify(backlogRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBacklog_WhenBacklogNotExists_ShouldThrowException() {
        // Arrange
        when(backlogRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> backlogService.deleteBacklog(1L));
        verify(backlogRepository, times(1)).existsById(1L);
        verify(backlogRepository, never()).deleteById(any());
    }


    @Test
    void testSearchBacklogsByName() {
        String keyword = "feature";

        Project mockProject = Project.builder()
                .id(1L)
                .name("Project Feature")
                .build();

        ProductBacklog backlog = ProductBacklog.builder()
                .id(1L)
                .name("Feature A")
                .project(mockProject) // <-- cette ligne est essentielle
                .build();

        when(backlogRepository.findByNameContainingIgnoreCase(keyword)).thenReturn(List.of(backlog));

        List<ProductBacklogDTO> result = backlogService.searchBacklogsByName(keyword);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().contains("Feature"));
        assertEquals(1L, result.get(0).getProjectId()); // pour valider le mapping
    }




}