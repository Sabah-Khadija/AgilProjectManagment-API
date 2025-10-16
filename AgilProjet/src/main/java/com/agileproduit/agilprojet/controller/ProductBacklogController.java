package com.agileproduit.agilprojet.controller;

import com.agileproduit.agilprojet.dto.ProductBacklogDTO;
import com.agileproduit.agilprojet.service.ProductBacklogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ProductBacklog")
@Tag(name = "Product Backlog Management", description = "Endpoints for managing product backlogs")
@SecurityRequirement(name = "bearerAuth")
public class ProductBacklogController {

    private final ProductBacklogService backlogService;

    public ProductBacklogController(ProductBacklogService backlogService) {
        this.backlogService = backlogService;
    }

    @GetMapping
    @Operation(summary = "Get all backlogs", description = "Retrieve a list of all product backlogs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class)))
    })
    public ResponseEntity<List<ProductBacklogDTO>> getAllBacklogs() {
        List<ProductBacklogDTO> backlogs = backlogService.getAllBacklogs();
        return ResponseEntity.ok(backlogs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get backlog by ID", description = "Retrieve a specific product backlog by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backlog found",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class))),
            @ApiResponse(responseCode = "404", description = "Backlog not found")
    })
    public ResponseEntity<ProductBacklogDTO> getBacklogById(
            @Parameter(description = "ID of backlog to be retrieved") @PathVariable @NotNull Long id) {
        ProductBacklogDTO backlogDTO = backlogService.getBacklogById(id);
        return ResponseEntity.ok(backlogDTO);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @PostMapping
    @Operation(summary = "Create a new backlog", description = "Create a new product backlog (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backlog created successfully",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<ProductBacklogDTO> createBacklog(
            @Parameter(description = "Backlog object to be created") @Valid @RequestBody ProductBacklogDTO backlogDTO) {
        ProductBacklogDTO createdBacklog = backlogService.createBacklog(backlogDTO);
        return ResponseEntity.ok(createdBacklog);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @PutMapping("/{id}")
    @Operation(summary = "Update backlog", description = "Update an existing product backlog (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backlog updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Backlog not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<ProductBacklogDTO> updateBacklog(
            @Parameter(description = "ID of backlog to be updated") @PathVariable @NotNull Long id,
            @Parameter(description = "Updated backlog object") @Valid @RequestBody ProductBacklogDTO backlogDTO) {
        ProductBacklogDTO updatedBacklog = backlogService.updateBacklog(id, backlogDTO);
        return ResponseEntity.ok(updatedBacklog);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete backlog", description = "Delete a product backlog (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Backlog deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Backlog not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<Void> deleteBacklog(
            @Parameter(description = "ID of backlog to be deleted") @PathVariable @NotNull Long id) {
        backlogService.deleteBacklog(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/project/{projectName}")
    @Operation(summary = "Get backlogs by project", description = "Retrieve all backlogs for a specific project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved backlogs",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class))),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<List<ProductBacklogDTO>> getBacklogsByProject(
            @Parameter(description = "Name of project to filter backlogs") @PathVariable String projectName) {
        return ResponseEntity.ok(backlogService.getBacklogsByProjectName(projectName));
    }

    @GetMapping("/search")
    @Operation(summary = "Search backlogs", description = "Search backlogs by name (partial match)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved matching backlogs",
                    content = @Content(schema = @Schema(implementation = ProductBacklogDTO.class)))
    })
    public ResponseEntity<List<ProductBacklogDTO>> searchBacklogs(
            @Parameter(description = "Name (or part of name) to search for") @RequestParam String name) {
        return ResponseEntity.ok(backlogService.searchBacklogsByName(name));
    }


}