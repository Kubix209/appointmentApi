package com.example.medicalappointments.common;

import com.example.medicalappointments.common.exception.*;
import com.example.medicalappointments.common.exception.dto.ExceptionDto;
import com.example.medicalappointments.common.exception.dto.ValidationExceptionDto;
import com.example.medicalappointments.common.exception.dto.ViolationInfo;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationExceptionDto handleValidationException(MethodArgumentNotValidException exception) {
        List<ViolationInfo> violations = exception.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> {
                    String message = fieldError.getDefaultMessage();

                    if ("typeMismatch".equals(fieldError.getCode())) {
                        message = "INVALID_TYPE";
                    }

                    return new ViolationInfo(fieldError.getField(), message);
                })
                .toList();
        return new ValidationExceptionDto(violations);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ExceptionDto handleEntityNotFoundException(EntityNotFoundException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(OutsideWorkingHoursException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ExceptionDto handleOutsideWorkingHoursException(OutsideWorkingHoursException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(InvalidAppointmentTimeException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ExceptionDto handleInvalidAppointmentTimeException(InvalidAppointmentTimeException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(BookingLimitExceededException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ExceptionDto handleBookingLimitExceededException(BookingLimitExceededException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(AppointmentConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ExceptionDto handleAppointmentConflictException(AppointmentConflictException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(AppointmentNotInFutureException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ExceptionDto handleAppointmentNotInFutureException(AppointmentNotInFutureException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(InvalidSortDirectionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handleInvalidSortDirectionException(InvalidSortDirectionException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(InvalidSortFieldException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handleInvalidSortFieldException(InvalidSortFieldException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handleInvalidDateRangeException(InvalidDateRangeException exception) {
        return new ExceptionDto(exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ExceptionDto handleHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        return new ExceptionDto("Malformed JSON request");
    }
}
