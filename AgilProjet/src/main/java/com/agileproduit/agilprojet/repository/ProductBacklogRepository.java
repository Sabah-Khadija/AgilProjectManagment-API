package com.agileproduit.agilprojet.repository;
import com.agileproduit.agilprojet.model.ProductBacklog;
import com.agileproduit.agilprojet.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
    boolean existsByName(String name);

    List<ProductBacklog> findByProjectId(Long projectId);

    List<ProductBacklog> findByNameContainingIgnoreCase(String keyword);
    List<ProductBacklog> findByProjectName(String projectName);



}
