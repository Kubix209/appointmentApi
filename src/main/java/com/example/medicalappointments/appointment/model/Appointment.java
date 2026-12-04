package com.example.medicalappointments.appointment.model;

import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.patient.model.Patient;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Doctor doctor;
    @ManyToOne
    private Patient patient;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private String reason;
}
