package com.agileproduit.agilprojet.controller;

import com.agileproduit.agilprojet.dto.EpicDTO;
import com.agileproduit.agilprojet.service.EpicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/epics")
@Tag(name = "Epic Management", description = "Endpoints for managing Epics")
@SecurityRequirement(name = "bearerAuth")
public class EpicController {

    private final EpicService epicService;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
    }

    @GetMapping
    @Operation(summary = "Get all Epics", description = "Retrieve a list of all Epics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "204", description = "No Epics found")
    })
    public ResponseEntity<List<EpicDTO>> getAllEpics() {
        List<EpicDTO> epics = epicService.getAllEpics();
        return epics.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(epics);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Epic by ID", description = "Retrieve a specific Epic by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Epic found",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "404", description = "Epic not found")
    })
    public ResponseEntity<EpicDTO> getEpicById(
            @Parameter(description = "ID of the Epic to retrieve") @PathVariable Long id) {
        EpicDTO epic = epicService.getEpicById(id);
        return ResponseEntity.ok(epic);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @PostMapping
    @Operation(summary = "Create a new Epic",
            description = "Create a new Epic (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Epic created successfully",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<EpicDTO> createEpic(
            @Parameter(description = "Epic data to create") @Valid @RequestBody EpicDTO epicDTO) {
        EpicDTO savedEpic = epicService.createEpic(epicDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEpic);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @PutMapping("/{id}")
    @Operation(summary = "Update Epic",
            description = "Update an existing Epic (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Epic updated successfully",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Epic not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<EpicDTO> updateEpic(
            @Parameter(description = "ID of the Epic to update") @PathVariable Long id,
            @Parameter(description = "Updated Epic data") @Valid @RequestBody EpicDTO epicDTO) {
        EpicDTO updatedEpic = epicService.updateEpic(id, epicDTO);
        return ResponseEntity.ok(updatedEpic);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Epic",
            description = "Delete an Epic (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Epic deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Epic not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<Void> deleteEpic(
            @Parameter(description = "ID of the Epic to delete") @PathVariable Long id) {
        epicService.deleteEpic(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-product-backlog/{backlogId}")
    @Operation(summary = "Get Epics by Product Backlog ID",
            description = "Retrieve all Epics associated with a Product Backlog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved Epics",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "204", description = "No Epics found for this Product Backlog"),
            @ApiResponse(responseCode = "404", description = "Product Backlog not found")
    })
    public ResponseEntity<List<EpicDTO>> getEpicsByBacklogId(
            @Parameter(description = "ID of the Product Backlog") @PathVariable Long backlogId) {
        List<EpicDTO> epics = epicService.getEpicsByProductBacklogId(backlogId);
        return epics.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(epics);
    }

    @GetMapping("/search")
    @Operation(summary = "Search Epics",
            description = "Search Epics by keyword in name or description")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved matching Epics",
                    content = @Content(schema = @Schema(implementation = EpicDTO.class))),
            @ApiResponse(responseCode = "204", description = "No Epics match the search criteria")
    })
    public ResponseEntity<List<EpicDTO>> searchEpics(
            @Parameter(description = "Keyword to search for") @RequestParam String keyword) {
        List<EpicDTO> epics = epicService.searchEpicsByKeyword(keyword);
        return epics.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(epics);
    }
}