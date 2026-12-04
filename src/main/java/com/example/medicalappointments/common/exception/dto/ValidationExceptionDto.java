package com.example.medicalappointments.common.exception.dto;

import java.util.List;

public record ValidationExceptionDto(
        List<ViolationInfo> violations
) {
}
