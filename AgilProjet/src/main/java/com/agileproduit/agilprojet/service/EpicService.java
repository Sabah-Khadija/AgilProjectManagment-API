package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.EpicDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface EpicService {

    List<EpicDTO> getAllEpics();

    EpicDTO getEpicById(@NotNull Long id);

    EpicDTO createEpic(@Valid @NotNull EpicDTO epicDTO);

    EpicDTO updateEpic(@NotNull Long id, @Valid @NotNull EpicDTO epicDTO);

    void deleteEpic(@NotNull Long id);

     List<EpicDTO> getEpicsByProductBacklogId(Long backlogId);

     List<EpicDTO> searchEpicsByKeyword(String keyword) ;

}
