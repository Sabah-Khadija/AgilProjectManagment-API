package com.agileproduit.agilprojet.dto.response;


import com.agileproduit.agilprojet.model.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private String username;
    private String email;
    private Boolean active;
    private Role role;
}
