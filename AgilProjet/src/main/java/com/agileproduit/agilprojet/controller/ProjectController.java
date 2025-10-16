package com.agileproduit.agilprojet.controller;

import com.agileproduit.agilprojet.dto.ProjectDTO;
import com.agileproduit.agilprojet.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/projects")
@Tag(name = "Project Management", description = "Endpoints for managing projects")
public class ProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    @Operation(summary = "Get all projects", description = "Retrieve a list of all projects")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class))),
            @ApiResponse(responseCode = "204", description = "No projects found")
    })
    public ResponseEntity<List<ProjectDTO>> getAllProjects() {
        logger.info("Fetching all projects");
        List<ProjectDTO> projects = projectService.getAllProjects();
        return projects.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID", description = "Retrieve a specific project by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project found",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class))),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<ProjectDTO> getProjectById(
            @Parameter(description = "ID of project to be retrieved") @PathVariable Long id) {
        logger.info("Fetching project with id {}", id);
        ProjectDTO project = projectService.getProjectById(id);
        return ResponseEntity.ok(project);
    }

    @PostMapping
    @Operation(summary = "Create a new project", description = "Add a new project to the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Project created successfully",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ProjectDTO> createProject(
            @Parameter(description = "Project object to be created") @Valid @RequestBody ProjectDTO projectDTO) {
        logger.info("Creating new project: {}", projectDTO);
        ProjectDTO savedProject = projectService.createProject(projectDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProject);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update project", description = "Update an existing project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project updated successfully",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<ProjectDTO> updateProject(
            @Parameter(description = "ID of project to be updated") @PathVariable Long id,
            @Parameter(description = "Updated project object") @Valid @RequestBody ProjectDTO projectDTO) {
        logger.info("Updating project with id {}", id);
        ProjectDTO updatedProject = projectService.updateProject(id, projectDTO);
        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project", description = "Delete a project from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Project deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    public ResponseEntity<Void> deleteProject(
            @Parameter(description = "ID of project to be deleted") @PathVariable Long id) {
        logger.info("Deleting project with id {}", id);
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search projects by name", description = "Search projects containing the given name (partial match)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved matching projects",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class)))
    })
    public List<ProjectDTO> searchProjectsByName(
            @Parameter(description = "Name (or part of name) to search for") @RequestParam("name") String name) {
        return projectService.searchProjectsByName(name);
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter projects by date range", description = "Get projects within a specific date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully filtered projects",
                    content = @Content(schema = @Schema(implementation = ProjectDTO.class)))
    })
    public List<ProjectDTO> getProjectsBetweenDates(
            @Parameter(description = "Start date (format: yyyy-MM-dd)") @RequestParam("start") String start,
            @Parameter(description = "End date (format: yyyy-MM-dd)") @RequestParam("end") String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return projectService.getProjectsBetweenDates(startDate, endDate);
    }

    @GetMapping("/count")
    @Operation(summary = "Count all projects", description = "Get the total number of projects")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved project count")
    public long countAllProjects() {
        return projectService.countAllProjects();
    }
}