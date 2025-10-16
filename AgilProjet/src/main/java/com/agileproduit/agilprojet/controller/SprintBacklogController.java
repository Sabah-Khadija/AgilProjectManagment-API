package com.agileproduit.agilprojet.controller;

import com.agileproduit.agilprojet.dto.SprintBacklogDTO;
import com.agileproduit.agilprojet.dto.TaskDTO;
import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.service.SprintBacklogService;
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
@RequestMapping("/api/sprint-backlogs")
@Tag(name = "Sprint Backlog Management", description = "Endpoints for managing sprint backlogs and their tasks")
@SecurityRequirement(name = "bearerAuth")
public class SprintBacklogController {

    private final SprintBacklogService sprintBacklogService;

    public SprintBacklogController(SprintBacklogService sprintBacklogService) {
        this.sprintBacklogService = sprintBacklogService;
    }

    @GetMapping
    @Operation(summary = "Get all sprint backlogs", description = "Retrieve a list of all sprint backlogs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(schema = @Schema(implementation = SprintBacklogDTO.class))),
            @ApiResponse(responseCode = "204", description = "No sprint backlogs found")
    })
    public ResponseEntity<List<SprintBacklogDTO>> getAllSprintBacklogs() {
        List<SprintBacklogDTO> sprintBacklogs = sprintBacklogService.getAllSprintBacklogs();
        return sprintBacklogs.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(sprintBacklogs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sprint backlog by ID", description = "Retrieve a specific sprint backlog by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sprint backlog found",
                    content = @Content(schema = @Schema(implementation = SprintBacklogDTO.class))),
            @ApiResponse(responseCode = "404", description = "Sprint backlog not found")
    })
    public ResponseEntity<SprintBacklogDTO> getSprintBacklogById(
            @Parameter(description = "ID of the sprint backlog to retrieve") @PathVariable Long id) {
        SprintBacklogDTO sprintBacklog = sprintBacklogService.getSprintBacklogById(id);
        return ResponseEntity.ok(sprintBacklog);
    }

    @PostMapping
    @Operation(summary = "Create a new sprint backlog", description = "Create a new sprint backlog in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sprint backlog created successfully",
                    content = @Content(schema = @Schema(implementation = SprintBacklogDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<SprintBacklogDTO> createSprintBacklog(
            @Parameter(description = "Sprint backlog data to create") @Valid @RequestBody SprintBacklogDTO sprintBacklogDTO) {
        SprintBacklogDTO createdSprintBacklog = sprintBacklogService.createSprintBacklog(sprintBacklogDTO);
        return new ResponseEntity<>(createdSprintBacklog, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update sprint backlog", description = "Update an existing sprint backlog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sprint backlog updated successfully",
                    content = @Content(schema = @Schema(implementation = SprintBacklogDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Sprint backlog not found")
    })
    public ResponseEntity<SprintBacklogDTO> updateSprintBacklog(
            @Parameter(description = "ID of the sprint backlog to update") @PathVariable Long id,
            @Parameter(description = "Updated sprint backlog data") @Valid @RequestBody SprintBacklogDTO sprintBacklogDTO) {
        SprintBacklogDTO updatedSprintBacklog = sprintBacklogService.updateSprintBacklog(id, sprintBacklogDTO);
        return ResponseEntity.ok(updatedSprintBacklog);
    }



    @DeleteMapping("/{id}")
    @Operation(summary = "Delete sprint backlog", description = "Delete a sprint backlog from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sprint backlog deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Sprint backlog not found")
    })
    public ResponseEntity<Void> deleteSprintBacklog(
            @Parameter(description = "ID of the sprint backlog to delete") @PathVariable Long id) {
        sprintBacklogService.deleteSprintBacklog(id);
        return ResponseEntity.noContent().build();
    }




    @GetMapping("/{sprintBacklogId}/tasks")
    @Operation(summary = "Get tasks in sprint backlog",
            description = "Retrieve all tasks associated with a sprint backlog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved tasks",
                    content = @Content(schema = @Schema(implementation = Task.class))),
            @ApiResponse(responseCode = "404", description = "Sprint backlog not found"),
            @ApiResponse(responseCode = "204", description = "No tasks in sprint backlog")
    })
    public ResponseEntity<List<TaskDTO>> getTasksBySprintBacklogId(@PathVariable Long sprintBacklogId) {
        List<TaskDTO> taskDTOs = sprintBacklogService.getTasksBySprintBacklogId(sprintBacklogId);
        return ResponseEntity.ok(taskDTOs);
    }

}