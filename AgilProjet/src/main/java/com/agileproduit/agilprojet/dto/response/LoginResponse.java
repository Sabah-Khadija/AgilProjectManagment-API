package com.agileproduit.agilprojet.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class LoginResponse {
    private String token;
    private String username;
    private String role;
}

