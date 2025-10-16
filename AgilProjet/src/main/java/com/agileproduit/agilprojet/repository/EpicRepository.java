package com.agileproduit.agilprojet.repository;
import com.agileproduit.agilprojet.model.Epic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/*
* L’interface Repository permet d’interagir avec
*  la base de données grâce à Spring Data JPA.*/
@Repository
public interface EpicRepository extends JpaRepository<Epic, Long> {
}
