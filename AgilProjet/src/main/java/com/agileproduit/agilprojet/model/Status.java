package com.agileproduit.agilprojet.model;

public enum Status {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    A_TESTER("À tester"),
    TERMINE("Terminé"),
    VALIDE("Validé");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static Status fromDisplayName(String displayName) {
        for (Status status : values()) {
            if (status.displayName.equalsIgnoreCase(displayName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("No enum constant for display name: " + displayName);
    }

}