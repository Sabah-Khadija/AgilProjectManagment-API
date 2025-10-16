package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.ProjectDTO;
import com.agileproduit.agilprojet.model.Project;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProjectService {

        ProjectDTO createProject(ProjectDTO projectDTO);

        ProjectDTO getProjectById(Long id);

        List<ProjectDTO> getAllProjects();

        ProjectDTO updateProject(Long id, ProjectDTO projectDTO);

         List<ProjectDTO> searchProjectsByName(String name) ;

        long countAllProjects() ;

         List<ProjectDTO> getProjectsBetweenDates(LocalDate start, LocalDate end) ;

        void deleteProject(Long id);
    }

