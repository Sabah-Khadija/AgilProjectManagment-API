package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.ProductBacklogDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface ProductBacklogService {

    List<ProductBacklogDTO> getAllBacklogs();

    ProductBacklogDTO getBacklogById(@NotNull Long id);

    ProductBacklogDTO createBacklog(@Valid @NotNull ProductBacklogDTO backlogDTO);

    ProductBacklogDTO updateBacklog(@NotNull Long id, @Valid @NotNull ProductBacklogDTO backlogDTO);

    void deleteBacklog(@NotNull Long id);

    List<ProductBacklogDTO> getBacklogsByProjectName(String projectName) ;

    List<ProductBacklogDTO> searchBacklogsByName(String keyword);



}
