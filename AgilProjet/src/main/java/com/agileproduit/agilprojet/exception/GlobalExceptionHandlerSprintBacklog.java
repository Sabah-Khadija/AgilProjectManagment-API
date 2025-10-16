package com.agileproduit.agilprojet.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerSprintBacklog {

        // Gestion de l'exception lorsque le SprintBacklog n'est pas trouvé
        @ExceptionHandler(SprintBacklogExceptions.SprintBacklogNotFoundException.class)
        public ResponseEntity<String> handleSprintBacklogNotFoundException(SprintBacklogExceptions.SprintBacklogNotFoundException excp) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
        }

        // Gestion de l'exception lorsque la date du SprintBacklog est invalide
        @ExceptionHandler(SprintBacklogExceptions.InvalidSprintBacklogDateException.class)
        public ResponseEntity<String> handleInvalidSprintBacklogDateException(SprintBacklogExceptions.InvalidSprintBacklogDateException excp) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
        }

        // Gestion de l'exception lorsque le SprintBacklog existe déjà
        @ExceptionHandler(SprintBacklogExceptions.SprintBacklogAlreadyExistsException.class)
        public ResponseEntity<String> handleSprintBacklogAlreadyExistsException(SprintBacklogExceptions.SprintBacklogAlreadyExistsException excp) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
        }

        // Gestion de l'exception lorsque les tâches du SprintBacklog sont invalides ou manquantes
        @ExceptionHandler(SprintBacklogExceptions.InvalidSprintBacklogTasksException.class)
        public ResponseEntity<String> handleInvalidSprintBacklogTasksException(SprintBacklogExceptions.InvalidSprintBacklogTasksException excp) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
        }

        // Gestion d'une exception générale pour les erreurs non capturées
        @ExceptionHandler(Exception.class)
        public ResponseEntity<String> handleGlobalException(Exception excp) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
        }


}
