package com.example.medicalappointments.appointment.specification;

import com.example.medicalappointments.appointment.dto.AppointmentSearchCriteria;
import com.example.medicalappointments.appointment.model.Appointment;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class AppointmentSpecifications {

    public static Specification<Appointment> hasDoctorId(Long doctorId) {
        if (doctorId == null) {
            return Specification.unrestricted();
        } else {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("doctor").get("id"), doctorId);
        }
    }

    public static Specification<Appointment> hasPatientId(Long patientId) {
        if (patientId == null) {
            return Specification.unrestricted();
        } else {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("patient").get("id"), patientId);
        }
    }

    public static Specification<Appointment> hasFrom(LocalDateTime from) {
        if (from == null) {
            return Specification.unrestricted();
        } else {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.greaterThanOrEqualTo(root.get("dateTime"), from);
        }
    }

    public static Specification<Appointment> hasTo(LocalDateTime to) {
        if (to == null) {
            return Specification.unrestricted();
        } else {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.lessThanOrEqualTo(root.get("dateTime"), to);
        }
    }

    public static Specification<Appointment> hasReason(String reason) {
        if (reason == null) {
            return Specification.unrestricted();
        } else {
            return (root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("reason")), "%" + reason.toLowerCase() + "%");
        }
    }

    public static Specification<Appointment> fromCriteria(AppointmentSearchCriteria criteria) {
        return hasDoctorId(criteria.doctorId())
                .and(hasPatientId(criteria.patientId()))
                .and(hasFrom(criteria.from()))
                .and(hasTo(criteria.to()))
                .and(hasReason(criteria.reason()));
    }
}
