package com.agileproduit.agilprojet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerTask {

    // Gestion de l'exception TaskNotFoundException
    @ExceptionHandler(TaskExceptions.TaskNotFoundException.class)
    public ResponseEntity<String> handleTaskNotFoundException(TaskExceptions.TaskNotFoundException excp) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    // Gestion de l'exception InvalidTaskStatusException
    @ExceptionHandler(TaskExceptions.InvalidTaskStatusException.class)
    public ResponseEntity<String> handleInvalidTaskStatusException(TaskExceptions.InvalidTaskStatusException excp) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
    }

    // Gestion de l'exception TaskAlreadyAssignedToSprintBacklogException
    @ExceptionHandler(TaskExceptions.TaskAlreadyAssignedToSprintBacklogException.class)
    public ResponseEntity<String> handleTaskAlreadyAssignedToSprintBacklogException(TaskExceptions.TaskAlreadyAssignedToSprintBacklogException excp) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
    }

    // Gestion de l'exception InvalidTaskForSprintBacklogException
    @ExceptionHandler(TaskExceptions.InvalidTaskForSprintBacklogException.class)
    public ResponseEntity<String> handleInvalidTaskForSprintBacklogException(TaskExceptions.InvalidTaskForSprintBacklogException excp) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
    }

    // Gestion de l'exception TaskNotCompletedException
    @ExceptionHandler(TaskExceptions.TaskNotCompletedException.class)
    public ResponseEntity<String> handleTaskNotCompletedException(TaskExceptions.TaskNotCompletedException excp) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
    }

    // Gestion de l'exception TaskDeadlineExceededException
    @ExceptionHandler(TaskExceptions.TaskDeadlineExceededException.class)
    public ResponseEntity<String> handleTaskDeadlineExceededException(TaskExceptions.TaskDeadlineExceededException excp) {
        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(excp.getMessage());
    }

    // Gestion de l'exception TaskAlreadyExistsException
    @ExceptionHandler(TaskExceptions.TaskAlreadyExistsException.class)
    public ResponseEntity<String> handleTaskAlreadyExistsException(TaskExceptions.TaskAlreadyExistsException excp) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
    }

    // Gestion de l'exception SprintBacklogNotFoundException
    @ExceptionHandler(TaskExceptions.SprintBacklogNotFoundException.class)
    public ResponseEntity<String> handleSprintBacklogNotFoundException(TaskExceptions.SprintBacklogNotFoundException excp) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    // Gestion des autres exceptions générales
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception excp) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
    }
}
