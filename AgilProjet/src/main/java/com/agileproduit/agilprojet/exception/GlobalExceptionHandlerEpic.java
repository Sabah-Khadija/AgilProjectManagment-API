package com.agileproduit.agilprojet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerEpic {

    @ExceptionHandler(EpicExceptions.EpicNotFoundException.class)
    public ResponseEntity<String> handleEpicNotFoundException(EpicExceptions.EpicNotFoundException excp) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    @ExceptionHandler(EpicExceptions.ProductBacklogNotFoundException.class)
    public ResponseEntity<String> handleProductBacklogNotFoundException(EpicExceptions.ProductBacklogNotFoundException excp) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    @ExceptionHandler(EpicExceptions.EpicAlreadyExistsException.class)
    public ResponseEntity<String> handleEpicAlreadyExistsException(EpicExceptions.EpicAlreadyExistsException excp) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception excp) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
    }
}

