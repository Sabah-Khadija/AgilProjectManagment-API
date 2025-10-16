package com.agileproduit.agilprojet.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerUser {

    @ExceptionHandler(UserExceptions.UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(UserExceptions.UserNotFoundException excp) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(excp.getMessage());
    }

    @ExceptionHandler(UserExceptions.InvalidCredentialsException.class)
    public ResponseEntity<String> handleInvalidCredentialsException(UserExceptions.InvalidCredentialsException excp) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(excp.getMessage());
    }

    @ExceptionHandler(UserExceptions.InvalidRoleException.class)
    public ResponseEntity<String> handleInvalidRoleException(UserExceptions.InvalidRoleException excp) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(excp.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception excp) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue : " + excp.getMessage());
    }

}
