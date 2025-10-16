package com.agileproduit.agilprojet.serviceTest;

import com.agileproduit.agilprojet.dto.ProjectDTO;
import com.agileproduit.agilprojet.exception.ProjectExceptions;
import com.agileproduit.agilprojet.model.Project;
import com.agileproduit.agilprojet.repository.ProjectRepository;
import com.agileproduit.agilprojet.service.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private static final Long PROJECT_ID = 1L;
    private static final String PROJECT_NAME = "Project 1";
    private static final String PROJECT_DESCRIPTION = "Description 1";
    private static final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    private static final LocalDate END_DATE = LocalDate.of(2023, 12, 31);
    private static final String UPDATED_NAME = "Updated Project";
    private static final String UPDATED_DESCRIPTION = "Updated Description";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createProject_whenValidInput_thenReturnSavedProjectDTO() {
        ProjectDTO projectDTO = ProjectDTO.builder()
                .name(PROJECT_NAME)
                .description(PROJECT_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        Project savedProject = Project.builder()
                .id(PROJECT_ID)
                .name(PROJECT_NAME)
                .description(PROJECT_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        when(projectRepository.existsByName(PROJECT_NAME)).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        ProjectDTO result = projectService.createProject(projectDTO);

        assertNotNull(result);
        assertEquals(PROJECT_ID, result.getId());
        assertEquals(PROJECT_NAME, result.getName());

        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void createProject_whenProjectExists_thenThrowException() {
        ProjectDTO projectDTO = ProjectDTO.builder()
                .name(PROJECT_NAME)
                .description(PROJECT_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        when(projectRepository.existsByName(PROJECT_NAME)).thenReturn(true);

        assertThrows(ProjectExceptions.ProjectAlreadyExistsException.class,
                () -> projectService.createProject(projectDTO));

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void getProjectById_whenProjectExists_thenReturnProjectDTO() {
        Project project = Project.builder()
                .id(PROJECT_ID)
                .name(PROJECT_NAME)
                .description(PROJECT_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));

        ProjectDTO result = projectService.getProjectById(PROJECT_ID);

        assertNotNull(result);
        assertEquals(PROJECT_ID, result.getId());
        assertEquals(PROJECT_NAME, result.getName());

        verify(projectRepository, times(1)).findById(PROJECT_ID);
    }

    @Test
    void getProjectById_whenProjectNotExists_thenThrowException() {
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.empty());

        assertThrows(ProjectExceptions.ProjectNotFoundException.class,
                () -> projectService.getProjectById(PROJECT_ID));

        verify(projectRepository, times(1)).findById(PROJECT_ID);
    }

    @Test
    void updateProject_whenProjectExists_thenReturnUpdatedProjectDTO() {
        ProjectDTO projectDTO = ProjectDTO.builder()
                .name(UPDATED_NAME)
                .description(UPDATED_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        Project existingProject = Project.builder()
                .id(PROJECT_ID)
                .name(PROJECT_NAME)
                .description(PROJECT_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(existingProject));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectDTO result = projectService.updateProject(PROJECT_ID, projectDTO);

        assertNotNull(result);
        assertEquals(PROJECT_ID, result.getId());
        assertEquals(UPDATED_NAME, result.getName());
        assertEquals(UPDATED_DESCRIPTION, result.getDescription());

        verify(projectRepository, times(1)).findById(PROJECT_ID);
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void updateProject_whenProjectNotExists_thenThrowException() {
        ProjectDTO projectDTO = ProjectDTO.builder()
                .name(UPDATED_NAME)
                .description(UPDATED_DESCRIPTION)
                .startDate(START_DATE)
                .endDate(END_DATE)
                .build();

        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.empty());

        assertThrows(ProjectExceptions.ProjectNotFoundException.class,
                () -> projectService.updateProject(PROJECT_ID, projectDTO));

        verify(projectRepository, times(1)).findById(PROJECT_ID);
        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void deleteProject_whenProjectExists_thenDeleteSuccessfully() {
        when(projectRepository.existsById(PROJECT_ID)).thenReturn(true);

        projectService.deleteProject(PROJECT_ID);

        verify(projectRepository, times(1)).deleteById(PROJECT_ID);
    }

    @Test
    void deleteProject_whenProjectNotExists_thenThrowException() {
        when(projectRepository.existsById(PROJECT_ID)).thenReturn(false);

        assertThrows(ProjectExceptions.ProjectNotFoundException.class,
                () -> projectService.deleteProject(PROJECT_ID));

        verify(projectRepository, times(1)).existsById(PROJECT_ID);
        verify(projectRepository, never()).deleteById(PROJECT_ID);
    }



    @Test
    void testSearchProjectsByName() {
        // Given
        String keyword = "Agile";

        Project project = Project.builder()
                .id(1L)
                .name("Agile Project")
                .description("Test Agile")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 12, 31))
                .build();

        when(projectRepository.findByNameContainingIgnoreCase(keyword)).thenReturn(List.of(project));

        // When
        List<ProjectDTO> result = projectService.searchProjectsByName(keyword);

        // Then
        assertEquals(1, result.size());
        assertEquals("Agile Project", result.get(0).getName());
        verify(projectRepository, times(1)).findByNameContainingIgnoreCase(keyword);
    }

    @Test
    void testCountAllProjects() {
        // Given
        long expectedCount = 5L;
        when(projectRepository.count()).thenReturn(expectedCount);

        // When
        long actualCount = projectService.countAllProjects();

        // Then
        assertEquals(expectedCount, actualCount);
        verify(projectRepository, times(1)).count();
    }

    @Test
    void testGetProjectsBetweenDates() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        Project project1 = Project.builder()
                .id(1L)
                .name("Projet Alpha")
                .description("Description 1")
                .startDate(LocalDate.of(2024, 3, 10))
                .endDate(LocalDate.of(2024, 9, 15))
                .build();

        Project project2 = Project.builder()
                .id(2L)
                .name("Projet Beta")
                .description("Description 2")
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 11, 30))
                .build();

        when(projectRepository.findByStartDateAfterAndEndDateBefore(startDate, endDate))
                .thenReturn(List.of(project1, project2));

        // When
        List<ProjectDTO> result = projectService.getProjectsBetweenDates(startDate, endDate);

        // Then
        assertEquals(2, result.size());
        assertEquals("Projet Alpha", result.get(0).getName());
        assertEquals("Projet Beta", result.get(1).getName());
        verify(projectRepository, times(1))
                .findByStartDateAfterAndEndDateBefore(startDate, endDate);
    }





}
