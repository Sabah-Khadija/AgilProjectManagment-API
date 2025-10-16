package com.agileproduit.agilprojet.model;
import lombok.*;
import jakarta.persistence.*;


@Entity
@Data  // Lombok génère automatiquement les getters, setters, toString, equals et hashCode
@NoArgsConstructor  // Génère un constructeur sans argument
@AllArgsConstructor
@Builder // Génère un constructeur avec tous les arguments
public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String username;
        private String password;
        private String email;
        private Boolean active;

        @Enumerated(EnumType.STRING)
        private Role role;  // Utilisation de l'énumération Role pour attribuer un seul rôle

        // Le code Lombok génère les getters, setters, toString, equals, et hashCode
    }


