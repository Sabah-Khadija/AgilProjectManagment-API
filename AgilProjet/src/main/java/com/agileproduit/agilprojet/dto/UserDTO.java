package com.agileproduit.agilprojet.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import com.agileproduit.agilprojet.model.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder  // Ajouter cette annotation
public class UserDTO {

        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        private String username;

        @NotBlank(message = "Le mot de passe est obligatoire")
        private String password;

        @Email(message = "L'email doit être au format valide")
        @NotBlank(message = "L'email est obligatoire")
        private String email;

        @NotNull(message = "L'état actif est obligatoire")
        private Boolean active;

        @NotNull(message = "Le rôle est obligatoire")
        private Role role;
}
