package com.example.medicalappointments.doctor.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
@Getter
public enum Specialization {
    FAMILY_MEDICINE(20),
    CARDIOLOGY(30),
    DERMATOLOGY(30);

    private final int durationMinutes;

    public static int maxDurationMinutes() {
        return Arrays.stream(values())
                .mapToInt(Specialization::getDurationMinutes)
                .max()
                .orElseThrow();
    }
}
