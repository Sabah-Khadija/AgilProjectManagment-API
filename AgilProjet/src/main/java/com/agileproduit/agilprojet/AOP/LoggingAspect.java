package com.agileproduit.agilprojet.AOP;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.agileproduit.agilprojet.model.Role;
import com.agileproduit.agilprojet.repository.UserRepository;

import java.util.Optional;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    private final UserRepository userRepository;

    // Injection de UserRepository pour obtenir le rôle de l'utilisateur
    public LoggingAspect(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Pointcut pour toutes les méthodes dans le package Service.Impl
    @Pointcut("execution(* com.agileproduit.agilprojet.service..*(..))")
    public void serviceMethods() {}

    // Avant l'exécution de chaque méthode
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Role: {} is calling method: {} with arguments: {}",
                getCurrentUserRole(),
                joinPoint.getSignature().toShortString(),  // Version courte de la signature
                joinPoint.getArgs());      // Affiche les arguments
    }

    // Après le retour d'une méthode avec succès
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("Role: {} successfully completed method: {} with result: {}",
                getCurrentUserRole(),
                joinPoint.getSignature().toShortString(),
                result);
    }

    // En cas d'exception lancée par la méthode
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("Role: {} caused exception in method: {} - Message: {}",
                getCurrentUserRole(),
                joinPoint.getSignature().toShortString(),
                ex.getMessage());
    }

    // Méthode pour obtenir le rôle de l'utilisateur courant à partir du UserRepository
    private String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Optional<Role> optionalRole = userRepository.findUserRoleByUsername(auth.getName());

            return optionalRole
                    .map(Role::name) // Si le rôle est présent, retourne son nom
                    .orElse("No Role Assigned"); // Sinon, retourne ce message
        }

        return "Anonymous"; // Utilisateur non connecté ou non authentifié
    }

}
