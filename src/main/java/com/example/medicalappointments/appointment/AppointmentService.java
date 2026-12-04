package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.dto.AppointmentDto;
import com.example.medicalappointments.appointment.dto.CreateAppointmentCommand;
import com.example.medicalappointments.appointment.model.Appointment;
import com.example.medicalappointments.appointment.sort.AppointmentSortField;
import com.example.medicalappointments.common.exception.*;
import com.example.medicalappointments.doctor.DoctorRepository;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.doctor.model.Specialization;
import com.example.medicalappointments.patient.PatientRepository;
import com.example.medicalappointments.patient.model.Patient;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final int FAMILY_MEDICINE_DURATION_MINUTES = 20;
    private static final int SPECIALIST_DURATION_MINUTES = 30;
    private static final int MAX_BOOKING_DAYS = 30;
    private static final int SLOT_INTERVAL_MINUTES = 10;
    private static final int MAX_APPOINTMENT_DURATION_MINUTES =
            Math.max(FAMILY_MEDICINE_DURATION_MINUTES, SPECIALIST_DURATION_MINUTES);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    private boolean hasAppointmentConflict(List<Appointment> appointments, LocalDateTime from, LocalDateTime to) {
        for (Appointment appointment : appointments) {
            LocalDateTime existingAppointmentFrom = appointment.getDateTime();
            LocalDateTime existingAppointmentTo = appointment.getDateTime().plusMinutes(appointment.getDurationMinutes());
            if (from.isBefore(existingAppointmentTo) &&
                    to.isAfter(existingAppointmentFrom)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentDto save(CreateAppointmentCommand command) {
        Doctor doctor = doctorRepository.findWithLockById(command.doctorId()).orElseThrow(
                () -> new EntityNotFoundException("Doctor with Id " + command.doctorId() + " does not exist"));

        Patient patient = patientRepository.findWithLockById(command.patientId()).orElseThrow(
                () -> new EntityNotFoundException("Patient with Id " + command.patientId() + " does not exist"));

        int durationMinutes;

        if (doctor.getSpecialization() == (Specialization.FAMILY_MEDICINE)) {
            durationMinutes = FAMILY_MEDICINE_DURATION_MINUTES;
        } else {
            durationMinutes = SPECIALIST_DURATION_MINUTES;
        }

        LocalDateTime from = command.dateTime();

        if (from.isAfter(LocalDateTime.now().plusDays(MAX_BOOKING_DAYS))) {
            throw new BookingLimitExceededException("Appointment cannot be booked more than " + MAX_BOOKING_DAYS + " days in advance");
        }

        LocalDateTime to = command.dateTime().plusMinutes(durationMinutes);

        if (command.dateTime().getDayOfWeek() == DayOfWeek.SATURDAY ||
                command.dateTime().getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working days");
        }

        if (from.toLocalTime().isBefore(LocalTime.of(8, 0)) ||
                to.toLocalTime().isAfter(LocalTime.of(16, 0)) ||
                !to.toLocalDate().equals(from.toLocalDate())) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working hours");
        }

        if (from.toLocalTime().isBefore(LocalTime.of(11, 30)) &&
                to.toLocalTime().isAfter(LocalTime.of(11, 0))) {
            throw new OutsideWorkingHoursException("Appointment must be scheduled within working hours");
        }

        if (from.getMinute() % SLOT_INTERVAL_MINUTES != 0 ||
                from.getSecond() != 0 ||
                from.getNano() != 0) {
            throw new InvalidAppointmentTimeException("Appointment must start at a " + SLOT_INTERVAL_MINUTES + " minute interval");
        }

        List<Appointment> doctorsAppointments = appointmentRepository.findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
                doctor, from.minusMinutes(MAX_APPOINTMENT_DURATION_MINUTES), to);

        if (hasAppointmentConflict(doctorsAppointments, from, to)) {
            throw new AppointmentConflictException("Doctor is not available at the selected time");
        }

        List<Appointment> patientAppointments = appointmentRepository.findAllByPatientAndDateTimeGreaterThanAndDateTimeLessThan(
                patient, from.minusMinutes(MAX_APPOINTMENT_DURATION_MINUTES), to);

        if (hasAppointmentConflict(patientAppointments, from, to)) {
            throw new AppointmentConflictException("Patient is not available at the selected time");
        }

        if (!from.isAfter(LocalDateTime.now())) {
            throw new AppointmentNotInFutureException("Appointment must be scheduled in the future");
        }

        Appointment appointment = CreateAppointmentCommand.toEntity(command, doctor, patient, durationMinutes);
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return AppointmentDto.fromEntity(savedAppointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> findAll(Long doctorId, Long patientId, LocalDateTime from, LocalDateTime to,
                                        String reason, String sortBy, String direction) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidDateRangeException("Start date must not be after end date");
        }

        AppointmentSortField appointmentSortField = AppointmentSortField.fromSortBy(sortBy);

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new InvalidSortDirectionException("Invalid sort direction: " + direction);
        }

        Sort sort = Sort.by(sortDirection, appointmentSortField.getProperty());
        Specification<Appointment> specification = Specification.unrestricted();

        if (doctorId != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("doctor").get("id"), doctorId));
        }
        if (patientId != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("patient").get("id"), patientId));
        }
        if (from != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.greaterThanOrEqualTo(root.get("dateTime"), from));
        }
        if (to != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.lessThanOrEqualTo(root.get("dateTime"), to));
        }
        if (reason != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("reason")), "%" + reason.toLowerCase() + "%"));
        }

        return appointmentRepository.findAll(specification, sort).stream()
                .map(AppointmentDto::fromEntity)
                .toList();
    }

}
