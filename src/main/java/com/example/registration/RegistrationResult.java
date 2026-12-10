package com.example.registration;

public record RegistrationResult(RegistrationStatus status, String learnerId, String message) {
    public static RegistrationResult of(RegistrationStatus status, String learnerId, String message) {
        return new RegistrationResult(status, learnerId, message);
    }
}
