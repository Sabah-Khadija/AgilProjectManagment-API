package com.agileproduit.agilprojet;

import com.agileproduit.agilprojet.model.Role;
import com.agileproduit.agilprojet.model.User;
import com.agileproduit.agilprojet.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@SpringBootApplication
public class AgilProjetApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgilProjetApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return (args) -> {
            List<User> users = List.of(
                    User.builder()
                            .username("khadija")
                            .email("admin@example.com")
                            .password(passwordEncoder.encode("khadija"))
                            .role(Role.ADMIN)
                            .active(true)
                            .build(),

                    User.builder()
                            .username("po")
                            .email("po@example.com")
                            .password(passwordEncoder.encode("po"))
                            .role(Role.PRODUCT_OWNER)
                            .active(true)
                            .build(),

                    User.builder()
                            .username("sm")
                            .email("sm@example.com")
                            .password(passwordEncoder.encode("sm"))
                            .role(Role.SCRUM_MASTER)
                            .active(true)
                            .build(),

                    User.builder()
                            .username("dev")
                            .email("dev@example.com")
                            .password(passwordEncoder.encode("dev"))
                            .role(Role.DEVELOPER)
                            .active(true)
                            .build()
            );

            for (User user : users) {
                if (!userRepository.existsByUsername(user.getUsername())) {
                    userRepository.save(user);
                    System.out.println("Utilisateur " + user.getUsername() + " créé avec succès");
                } else {
                    System.out.println("L'utilisateur " + user.getUsername() + " existe déjà");
                }
            }
        };
    }
}
/*Vous pouvez tester l'application en suivant ces étapes :

Ouvre XAMPP et démarre la base de données.

Assure-toi que la base s'appelle agil.

Lance l'application.

Accède à Swagger via : http://localhost:8080/swagger-ui/index.html*/