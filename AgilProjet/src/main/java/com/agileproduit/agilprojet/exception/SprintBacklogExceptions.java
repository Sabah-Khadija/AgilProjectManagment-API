package com.agileproduit.agilprojet.exception;

public class SprintBacklogExceptions {


        // Exception lorsque le SprintBacklog n'est pas trouvé
        public static class SprintBacklogNotFoundException extends RuntimeException {
            public SprintBacklogNotFoundException(String message) {
                super(message);
            }
        }

        // Exception lorsque la date du SprintBacklog est invalide (ex. : la date de fin est antérieure à la date de début)
        public static class InvalidSprintBacklogDateException extends RuntimeException {
            public InvalidSprintBacklogDateException(String message) {
                super(message);
            }
        }

        // Exception lorsque le SprintBacklog existe déjà
        public static class SprintBacklogAlreadyExistsException extends RuntimeException {
            public SprintBacklogAlreadyExistsException(String message) {
                super(message);
            }
        }

        // Exception lorsque des tâches sont manquantes ou invalides pour un SprintBacklog
        public static class InvalidSprintBacklogTasksException extends RuntimeException {
            public InvalidSprintBacklogTasksException(String message) {
                super(message);
            }
        }
    }


