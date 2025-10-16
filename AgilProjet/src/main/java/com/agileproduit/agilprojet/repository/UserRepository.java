package com.agileproduit.agilprojet.repository;

import com.agileproduit.agilprojet.model.User;
import com.agileproduit.agilprojet.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Récupérer un utilisateur par son username
    Optional<User> findByUsername(String username);

    // Vérifier si un utilisateur existe avec ce username
    boolean existsByUsername(String username);

    // Récupérer uniquement le rôle d'un utilisateur par son username
    @Query("SELECT u.role FROM User u WHERE u.username = :username")
    Optional<Role> findUserRoleByUsername(@Param("username") String username);

    // Récupérer la liste des utilisateurs ayant un certain rôle
    List<User> findByRole(Role role);

}
