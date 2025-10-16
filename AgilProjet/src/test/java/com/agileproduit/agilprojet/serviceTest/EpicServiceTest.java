package com.agileproduit.agilprojet.serviceTest;

import com.agileproduit.agilprojet.dto.EpicDTO;
import com.agileproduit.agilprojet.model.Epic;
import com.agileproduit.agilprojet.model.ProductBacklog;
import com.agileproduit.agilprojet.repository.EpicRepository;
import com.agileproduit.agilprojet.repository.ProductBacklogRepository;
import com.agileproduit.agilprojet.service.EpicServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EpicServiceTest {

    @Mock
    private EpicRepository epicRepository;

    @Mock
    private ProductBacklogRepository backlogRepository;

    @InjectMocks
    private EpicServiceImpl epicService;

    // Constantes de test
    private static final Long EPIC_ID = 1L;
    private static final Long BACKLOG_ID = 1L;
    private static final String EPIC_TITLE = "Epic Test";
    private static final String EPIC_DESC = "Description Test";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllEpics_whenEpicsExist_returnsEpicDTOList() {
        // Arrange
        ProductBacklog backlog = buildTestBacklog();
        Epic epic1 = buildTestEpic(backlog);
        Epic epic2 = buildTestEpic(backlog).toBuilder()
                .id(2L)
                .title("Epic 2")
                .build();

        when(epicRepository.findAll()).thenReturn(Arrays.asList(epic1, epic2));

        // Act
        List<EpicDTO> result = epicService.getAllEpics();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertAll(
                () -> assertEquals(EPIC_TITLE, result.get(0).getTitle()),
                () -> assertEquals("Epic 2", result.get(1).getTitle())
        );
        verify(epicRepository).findAll();
    }

    @Test
    void getEpicById_whenExists_returnsEpicDTO() {
        // Arrange
        ProductBacklog backlog = buildTestBacklog();
        Epic epic = buildTestEpic(backlog);

        when(epicRepository.findById(EPIC_ID)).thenReturn(Optional.of(epic));

        // Act
        EpicDTO result = epicService.getEpicById(EPIC_ID);

        // Assert
        assertNotNull(result);
        assertAll(
                () -> assertEquals(EPIC_ID, result.getId()),
                () -> assertEquals(EPIC_TITLE, result.getTitle()),
                () -> assertEquals(BACKLOG_ID, result.getProductBacklogId())
        );
        verify(epicRepository).findById(EPIC_ID);
    }


    @Test
    void updateEpic_whenExists_returnsUpdatedEpicDTO() {
        // Arrange
        EpicDTO dto = new EpicDTO();
        dto.setTitle("Updated Epic");
        dto.setDescription(EPIC_DESC);
        dto.setProductBacklogId(BACKLOG_ID);

        ProductBacklog backlog = buildTestBacklog();
        Epic existingEpic = buildTestEpic(backlog);

        when(epicRepository.findById(EPIC_ID)).thenReturn(Optional.of(existingEpic));
        when(epicRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        EpicDTO result = epicService.updateEpic(EPIC_ID, dto);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Epic", result.getTitle());
    }
    @Test
    void deleteEpic_whenExists_deletesSuccessfully() {
        // Arrange
        when(epicRepository.existsById(EPIC_ID)).thenReturn(true);

        // Act & Assert
        assertDoesNotThrow(() -> epicService.deleteEpic(EPIC_ID));
        verify(epicRepository).deleteById(EPIC_ID);
    }

    // Méthodes utilitaires
    private ProductBacklog buildTestBacklog() {
        return ProductBacklog.builder()
                .id(BACKLOG_ID)
                .name("Backlog Test")
                .build();
    }

    private Epic buildTestEpic(ProductBacklog backlog) {
        return Epic.builder()
                .id(EPIC_ID)
                .title(EPIC_TITLE)
                .description(EPIC_DESC)
                .productBacklog(backlog)
                .build();
    }

    private EpicDTO buildTestEpicDTO() {
        return EpicDTO.builder()
                .title(EPIC_TITLE)
                .description(EPIC_DESC)
                .productBacklogId(BACKLOG_ID)
                .build();
    }

    // Tests d'erreurs
    @Test
    void getEpicById_whenNotExists_throwsException() {
        when(epicRepository.findById(EPIC_ID)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> epicService.getEpicById(EPIC_ID));

        assertEquals("Epic non trouvé avec l'id : " + EPIC_ID, exception.getMessage());
    }

    @Test
    void createEpic_whenBacklogNotExists_throwsException() {
        EpicDTO dto = buildTestEpicDTO();
        when(backlogRepository.findById(BACKLOG_ID)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> epicService.createEpic(dto));

        assertEquals("Product Backlog non trouvé pour l'ID : " + BACKLOG_ID, exception.getMessage());

    }

    @Test
    void getEpicsByProductBacklogId_whenBacklogExists_returnsEpicDTOList() {
        // Arrange
        ProductBacklog backlog = buildTestBacklog();
        Epic epic1 = buildTestEpic(backlog);
        Epic epic2 = buildTestEpic(backlog).toBuilder()
                .id(2L)
                .title("Epic 2")
                .build();

        // Créer un epic qui n'appartient pas à ce backlog
        ProductBacklog otherBacklog = buildTestBacklog().toBuilder().id(2L).build();
        Epic epicOtherBacklog = buildTestEpic(otherBacklog);

        when(backlogRepository.existsById(BACKLOG_ID)).thenReturn(true);
        when(epicRepository.findAll()).thenReturn(Arrays.asList(epic1, epic2, epicOtherBacklog));

        // Act
        List<EpicDTO> result = epicService.getEpicsByProductBacklogId(BACKLOG_ID);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertAll(
                () -> assertEquals(EPIC_ID, result.get(0).getId()),
                () -> assertEquals(2L, result.get(1).getId()),
                () -> assertTrue(result.stream().allMatch(dto -> dto.getProductBacklogId().equals(BACKLOG_ID)))
        );
        verify(backlogRepository).existsById(BACKLOG_ID);
        verify(epicRepository).findAll();
    }

    @Test
    void getEpicsByProductBacklogId_whenBacklogNotExists_throwsException() {
        // Arrange
        when(backlogRepository.existsById(BACKLOG_ID)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> epicService.getEpicsByProductBacklogId(BACKLOG_ID));

        assertEquals("Product Backlog non trouvé avec l'id : " + BACKLOG_ID, exception.getMessage());
        verify(backlogRepository).existsById(BACKLOG_ID);
    }

    @Test
    void searchEpicsByKeyword_whenKeywordMatchesTitle_returnsFilteredEpics() {
        // Arrange
        ProductBacklog backlog = buildTestBacklog();
        Epic epic1 = buildTestEpic(backlog);
        Epic epic2 = buildTestEpic(backlog).toBuilder()
                .id(2L)
                .title("Autre Epic")
                .description("Description différente")
                .build();
        Epic epic3 = buildTestEpic(backlog).toBuilder()
                .id(3L)
                .title("Sans rapport")
                .description("Test")
                .build();

        when(epicRepository.findAll()).thenReturn(Arrays.asList(epic1, epic2, epic3));

        // Act
        List<EpicDTO> result = epicService.searchEpicsByKeyword("Epic");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertAll(
                () -> assertTrue(result.stream().anyMatch(dto -> dto.getTitle().equals("Epic Test"))),
                () -> assertTrue(result.stream().anyMatch(dto -> dto.getTitle().equals("Autre Epic"))),
                () -> assertFalse(result.stream().anyMatch(dto -> dto.getTitle().equals("Sans rapport")))
        );
        verify(epicRepository).findAll();
    }


    @Test
    void searchEpicsByKeyword_whenNoMatch_returnsEmptyList() {
        // Arrange
        ProductBacklog backlog = buildTestBacklog();
        Epic epic1 = buildTestEpic(backlog);
        Epic epic2 = buildTestEpic(backlog).toBuilder()
                .id(2L)
                .title("Autre Epic")
                .description("Description différente")
                .build();

        when(epicRepository.findAll()).thenReturn(Arrays.asList(epic1, epic2));

        // Act
        List<EpicDTO> result = epicService.searchEpicsByKeyword("inexistant");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(epicRepository).findAll();
    }

    @Test
    void deleteEpic_whenNotExists_throwsException() {
        // Arrange
        when(epicRepository.existsById(EPIC_ID)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> epicService.deleteEpic(EPIC_ID));

        assertEquals("Epic non trouvé avec l'id : " + EPIC_ID, exception.getMessage());
        verify(epicRepository).existsById(EPIC_ID);
        verify(epicRepository, never()).deleteById(any());
    }
}