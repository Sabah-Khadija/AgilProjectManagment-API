package com.agileproduit.agilprojet.repository;


import com.agileproduit.agilprojet.model.SprintBacklog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {
    boolean existsByName(String name);
}
