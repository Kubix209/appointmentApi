package com.example.medicalappointments.common.exception;

public class AppointmentNotInFutureException extends RuntimeException {
    public AppointmentNotInFutureException(String message) {
        super(message);
    }
}
