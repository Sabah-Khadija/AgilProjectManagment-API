package com.agileproduit.agilprojet.exception;

public class ProductBacklogExceptions {


        public static class ProductBacklogNotFoundException extends RuntimeException {
            public ProductBacklogNotFoundException(String message) {
                super(message);
            }
        }

        public static class InvalidProductBacklogException extends RuntimeException {
            public InvalidProductBacklogException(String message) {
                super(message);
            }
        }

        public static class ProductBacklogAlreadyExistsException extends RuntimeException {
            public ProductBacklogAlreadyExistsException(String message) {
                super(message);
            }
        }

}
