package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.model.Appointment;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.patient.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long>,
        JpaSpecificationExecutor<Appointment> {

    List<Appointment> findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
            Doctor doctor,
            LocalDateTime from,
            LocalDateTime to);

    List<Appointment> findAllByPatientAndDateTimeGreaterThanAndDateTimeLessThan(
            Patient patient,
            LocalDateTime from,
            LocalDateTime to);
}
