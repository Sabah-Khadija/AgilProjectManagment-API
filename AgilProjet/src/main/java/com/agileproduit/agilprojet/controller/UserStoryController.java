package com.agileproduit.agilprojet.controller;

import com.agileproduit.agilprojet.dto.UserStoryDTO;
import com.agileproduit.agilprojet.model.Status;
import com.agileproduit.agilprojet.service.UserStoryService;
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
@RequestMapping("/api/user-stories")
@Tag(name = "User Story Management", description = "Endpoints for managing user stories")
@SecurityRequirement(name = "bearerAuth")
public class UserStoryController {

    private final UserStoryService userStoryService;

    public UserStoryController(UserStoryService userStoryService) {
        this.userStoryService = userStoryService;
    }

    @GetMapping
    @Operation(summary = "Get all user stories", description = "Retrieve a list of all user stories")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "204", description = "No user stories found")
    })
    public ResponseEntity<List<UserStoryDTO>> getAllUserStories() {
        List<UserStoryDTO> stories = userStoryService.getAllUserStories();
        return stories.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(stories);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user story by ID", description = "Retrieve a specific user story by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User story found",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "404", description = "User story not found")
    })
    public ResponseEntity<UserStoryDTO> getUserStoryById(
            @Parameter(description = "ID of the user story to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(userStoryService.getUserStoryById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new user story",
            description = "Create a new user story (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User story created successfully",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<UserStoryDTO> createUserStory(
            @Parameter(description = "User story data to create")
            @Valid @RequestBody UserStoryDTO userStoryDTO) {
        UserStoryDTO createdUserStory = userStoryService.createUserStory(userStoryDTO);
        return new ResponseEntity<>(createdUserStory, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user story", description = "Update an existing user story")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User story updated successfully",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "User story not found")
    })
    public ResponseEntity<UserStoryDTO> updateUserStory(
            @Parameter(description = "ID of the user story to update") @PathVariable Long id,
            @Parameter(description = "Updated user story data") @Valid @RequestBody UserStoryDTO userStoryDTO) {
        UserStoryDTO updatedUserStory = userStoryService.updateUserStory(id, userStoryDTO);
        return ResponseEntity.ok(updatedUserStory);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user story",
            description = "Delete a user story (PRODUCT_OWNER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User story deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User story not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - PRODUCT_OWNER role required")
    })
    public ResponseEntity<Void> deleteUserStory(
            @Parameter(description = "ID of the user story to delete") @PathVariable Long id) {
        userStoryService.deleteUserStory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Get user stories by role",
            description = "Retrieve user stories assigned to a specific role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user stories",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "204", description = "No user stories for this role")
    })
    public ResponseEntity<List<UserStoryDTO>> getUserStoriesByRole(
            @Parameter(description = "Role to filter by ('DEVELOPER', 'SCRUM_MASTER', 'PRODUCT_OWNER')")
            @PathVariable String role) {
        List<UserStoryDTO> stories = userStoryService.getUserStoriesByRole(role);
        return stories.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(stories);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get user stories by status",
            description = "Retrieve user stories with a specific status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user stories",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "204", description = "No user stories with this status")
    })
    public ResponseEntity<List<UserStoryDTO>> getUserStoriesByStatus(
            @Parameter(description = "Status to filter by",
                    schema = @Schema(implementation = Status.class))
            @PathVariable Status status) {
        List<UserStoryDTO> stories = userStoryService.getUserStoriesByStatus(status);
        return stories.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(stories);
    }



    @GetMapping("/epic/{epicId}")
    @Operation(summary = "Get user stories by epic",
            description = "Retrieve user stories belonging to a specific epic")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user stories",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "204", description = "No user stories in this epic"),
            @ApiResponse(responseCode = "404", description = "Epic not found")
    })
    public ResponseEntity<List<UserStoryDTO>> getUserStoriesByEpic(
            @Parameter(description = "ID of the epic") @PathVariable Long epicId) {
        List<UserStoryDTO> stories = userStoryService.getUserStoriesByEpic(epicId);
        return stories.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(stories);
    }



    @GetMapping("/search")
    @Operation(summary = "Search user stories",
            description = "Search user stories by title keyword")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved matching user stories",
                    content = @Content(schema = @Schema(implementation = UserStoryDTO.class))),
            @ApiResponse(responseCode = "204", description = "No matching user stories found")
    })
    public ResponseEntity<List<UserStoryDTO>> searchUserStoriesByTitle(
            @Parameter(description = "Keyword to search in titles") @RequestParam String keyword) {
        List<UserStoryDTO> stories = userStoryService.searchUserStoriesByTitle(keyword);
        return stories.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(stories);
    }

    @PreAuthorize("hasRole('PRODUCT_OWNER') or hasRole('SCRUM_MASTER')")
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update user story status",
            description = "Change the status of a user story (PRODUCT_OWNER or SCRUM_MASTER role required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "404", description = "User story not found"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Requires PRODUCT_OWNER or SCRUM_MASTER role")
    })
    public ResponseEntity<Void> updateUserStoryStatus(
            @Parameter(description = "ID of the user story to update") @PathVariable Long id,
            @Parameter(description = "New status for the user story",
                    schema = @Schema(implementation = Status.class))
            @RequestParam Status newStatus) {
        userStoryService.updateUserStoryStatus(id, newStatus);
        return ResponseEntity.noContent().build();
    }





    @GetMapping("/count-by-status")
    @Operation(summary = "Count user stories by status",
            description = "Get the count of user stories with a specific status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved count"),
            @ApiResponse(responseCode = "400", description = "Invalid status value")
    })
    public ResponseEntity<Long> countUserStoriesByStatus(
            @Parameter(description = "Status to count",
                    schema = @Schema(implementation = Status.class))
            @RequestParam Status status) {
        return ResponseEntity.ok(userStoryService.countUserStoriesByStatus(status));
    }
}