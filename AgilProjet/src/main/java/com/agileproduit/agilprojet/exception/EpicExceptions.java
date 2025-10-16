package com.agileproduit.agilprojet.exception;

public class EpicExceptions {

        public static class EpicNotFoundException extends RuntimeException {
            public EpicNotFoundException(String message) {
                super(message);
            }
        }

        public static class ProductBacklogNotFoundException extends RuntimeException {
            public ProductBacklogNotFoundException(String message) {
                super(message);
            }
        }

        public static class EpicAlreadyExistsException extends RuntimeException {
            public EpicAlreadyExistsException(String message) {
                super(message);
            }
        }
}


