package com.codenova.hospital.model;

public record Doctor(String id, String name, String specialization, String availableHours) {
    @Override
    public String toString() {
        return name + " - " + specialization + " (" + availableHours + ")";
    }
}
