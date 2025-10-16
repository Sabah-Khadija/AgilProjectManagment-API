package com.agileproduit.agilprojet.exception;

public class TaskExceptions {

    // Exception lorsque la tâche n'est pas trouvée
    public static class TaskNotFoundException extends RuntimeException {
        public TaskNotFoundException(String message) {
            super(message);
        }
    }

    // Exception lorsque le statut de la tâche est invalide
    public static class InvalidTaskStatusException extends RuntimeException {
        public InvalidTaskStatusException(String message) {
            super(message);
        }
    }

    // Exception lorsque la tâche est déjà associée à un SprintBacklog
    public static class TaskAlreadyAssignedToSprintBacklogException extends RuntimeException {
        public TaskAlreadyAssignedToSprintBacklogException(String message) {
            super(message);
        }
    }

    // Exception lorsque la tâche n'est pas valide pour l'affectation au SprintBacklog
    public static class InvalidTaskForSprintBacklogException extends RuntimeException {
        public InvalidTaskForSprintBacklogException(String message) {
            super(message);
        }
    }

    // Exception lorsque la tâche n'est pas terminée, mais est ajoutée à un SprintBacklog
    public static class TaskNotCompletedException extends RuntimeException {
        public TaskNotCompletedException(String message) {
            super(message);
        }
    }

    // Exception lorsque la tâche dépasse la date limite du SprintBacklog
    public static class TaskDeadlineExceededException extends RuntimeException {
        public TaskDeadlineExceededException(String message) {
            super(message);
        }
    }

    // Exception lorsque la tâche existe déjà
    public static class TaskAlreadyExistsException extends RuntimeException {
        public TaskAlreadyExistsException(String message) {
            super(message);
        }
    }

    // Exception lorsque le SprintBacklog n'est pas trouvé
    public static class SprintBacklogNotFoundException extends RuntimeException {
        public SprintBacklogNotFoundException(String message) {
            super(message);
        }
    }

    public static class TaskNotAssignedToSprintBacklogException extends RuntimeException {
        public TaskNotAssignedToSprintBacklogException(String message) {
            super(message);
        }
    }

}
