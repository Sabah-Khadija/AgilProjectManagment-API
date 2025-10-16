package com.agileproduit.agilprojet.repository;


import com.agileproduit.agilprojet.model.Task;
import com.agileproduit.agilprojet.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>{
    List<Task> findByStatus(TaskStatus status);

}
