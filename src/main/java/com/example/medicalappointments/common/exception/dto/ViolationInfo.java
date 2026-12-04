package com.example.medicalappointments.common.exception.dto;

public record ViolationInfo(
        String field,
        String message
) {
}
