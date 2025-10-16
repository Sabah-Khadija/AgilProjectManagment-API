package com.agileproduit.agilprojet.security.jwt;

import io.swagger.v3.oas.models.PathItem;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",         // 🔓 Auth routes (register, login, etc.)
                                "/api/auth/login",      // 🔓 Juste au cas où tu veux le spécifier séparément
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // User
                        .requestMatchers(HttpMethod.GET, "/api/users/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users/**").hasRole("ADMIN")


                        // Projet
                        .requestMatchers(HttpMethod.GET, "/api/projects/{id}").permitAll()
                        .requestMatchers("/api/projects/**").hasRole("PRODUCT_OWNER")


                        //ProductBacklog
                        //Get by name
                        .requestMatchers(HttpMethod.GET, "/api/ProductBacklog/{id}").permitAll()
                        .requestMatchers("/api/ProductBacklog/**").hasRole("PRODUCT_OWNER")


                        //epics
                        .requestMatchers(HttpMethod.POST, "/api/epics/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/epics/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/epics/**").hasRole("PRODUCT_OWNER")

                        //user-stories
                        .requestMatchers(HttpMethod.POST, "/api/user-stories/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/user-stories/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/user-stories/**").hasAnyRole("DEVELOPER", "PRODUCT_OWNER")


                        //sprint-backlogs
                        .requestMatchers(HttpMethod.GET, "/api/sprint-backlogs/{id}").permitAll()
                        .requestMatchers("/api/sprint-backlogs/**").hasRole("SCRUM_MASTER")



                        //tasks
                        .requestMatchers(HttpMethod.GET, "/api/tasks/{id}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/tasks/**").hasRole("SCRUM_MASTER")
                        .requestMatchers(HttpMethod.PUT, "/api/tasks/**").hasAnyRole("DEVELOPER", "SCRUM_MASTER")
                        .requestMatchers(HttpMethod.DELETE, "/api/tasks/**").hasRole("SCRUM_MASTER")
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
