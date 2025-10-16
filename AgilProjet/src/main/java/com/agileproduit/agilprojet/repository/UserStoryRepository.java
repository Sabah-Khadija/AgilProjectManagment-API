package com.agileproduit.agilprojet.repository;
import com.agileproduit.agilprojet.model.Role;
import com.agileproduit.agilprojet.model.Epic;
import com.agileproduit.agilprojet.model.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.agileproduit.agilprojet.model.Status;

import java.util.List;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long>{
    List<UserStory> findByRole(Role role);


    List<UserStory> findByStatus(Status status);

    List<UserStory> findByPriorityGreaterThan(int priority);


    List<UserStory> findByEpic(Epic epic);

    List<UserStory> findByEpicIsNull();

    List<UserStory> findByTitleContainingIgnoreCase(String keyword);


    long countByStatus(Status status);


}
