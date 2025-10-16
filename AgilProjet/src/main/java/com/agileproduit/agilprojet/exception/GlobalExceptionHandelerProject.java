package com.agileproduit.agilprojet.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandelerProject {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandelerProject.class);

    @ExceptionHandler(ProjectExceptions.ProjectNotFoundException.class)
    public ResponseEntity<String> handleProjectNotFoundException(ProjectExceptions.ProjectNotFoundException excp) {
        logger.error("Project not found: {}", excp.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    @ExceptionHandler(ProjectExceptions.InvalidProjectDateException.class)
    public ResponseEntity<String> handleInvalidProjectDateException(ProjectExceptions.InvalidProjectDateException excp) {
        logger.error("Invalid project date: {}", excp.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
    }

    @ExceptionHandler(ProjectExceptions.ProjectAlreadyExistsException.class)
    public ResponseEntity<String> handleProjectAlreadyExistsException(ProjectExceptions.ProjectAlreadyExistsException excp) {
        logger.error("Project already exists: {}", excp.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception excp) {
        logger.error("An unexpected error occurred: {}", excp.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
    }
}
