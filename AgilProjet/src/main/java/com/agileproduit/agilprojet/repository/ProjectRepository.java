
package com.agileproduit.agilprojet.repository;
import com.agileproduit.agilprojet.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long>{
    boolean existsByName(String name);
    List<Project> findByNameContainingIgnoreCase(String name);
    List<Project> findByStartDateAfterAndEndDateBefore(LocalDate start, LocalDate end);


}
