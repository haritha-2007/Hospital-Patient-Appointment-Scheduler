package com.codenova.hospital.model;

public record Patient(String id, String name, int age, String gender, String contactNumber) {
    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
