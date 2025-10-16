package com.agileproduit.agilprojet.exception;

public class ProjectExceptions {

        public static class ProjectNotFoundException extends RuntimeException {
            public ProjectNotFoundException(String message) {
                super(message);
            }
        }

        public static class InvalidProjectDateException extends RuntimeException {
            public InvalidProjectDateException(String message) {
                super(message);
            }
        }

        public static class ProjectAlreadyExistsException extends RuntimeException {
            public ProjectAlreadyExistsException(String message) {
                super(message);
            }
        }
}


