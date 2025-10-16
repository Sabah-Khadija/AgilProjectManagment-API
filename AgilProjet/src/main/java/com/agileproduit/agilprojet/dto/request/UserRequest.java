package com.agileproduit.agilprojet.dto.request;

import com.agileproduit.agilprojet.model.Role;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;

    @Email(message = "L'email doit être valide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;

    @NotNull(message = "L'état actif est obligatoire")
    private Boolean active;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role;
}

