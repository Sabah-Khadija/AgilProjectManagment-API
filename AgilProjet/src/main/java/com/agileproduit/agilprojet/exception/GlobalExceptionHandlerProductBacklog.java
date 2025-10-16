package com.agileproduit.agilprojet.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerProductBacklog {

        @ExceptionHandler(ProductBacklogExceptions.ProductBacklogNotFoundException.class)
        public ResponseEntity<String> handleProductBacklogNotFoundException(ProductBacklogExceptions.ProductBacklogNotFoundException excp) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
        }

        @ExceptionHandler(ProductBacklogExceptions.InvalidProductBacklogException.class)
        public ResponseEntity<String> handleInvalidProductBacklogException(ProductBacklogExceptions.InvalidProductBacklogException excp) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
        }

        @ExceptionHandler(ProductBacklogExceptions.ProductBacklogAlreadyExistsException.class)
        public ResponseEntity<String> handleProductBacklogAlreadyExistsException(ProductBacklogExceptions.ProductBacklogAlreadyExistsException excp) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(excp.getMessage());
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<String> handleGlobalException(Exception excp) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
        }
}


