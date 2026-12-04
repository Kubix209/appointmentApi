package com.example.medicalappointments.common.initialization;

import com.example.medicalappointments.doctor.DoctorRepository;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.doctor.model.Specialization;
import com.example.medicalappointments.patient.PatientRepository;
import com.example.medicalappointments.patient.model.Patient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Profile("!test")
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Override
    public void run(String... args) throws Exception {
        if (doctorRepository.count() == 0) {
            Doctor doctor1 = Doctor.builder()
                    .firstName("Jan")
                    .lastName("Rodzinny")
                    .specialization(Specialization.FAMILY_MEDICINE)
                    .build();

            Doctor doctor2 = Doctor.builder()
                    .firstName("Jan")
                    .lastName("Kardiologowy")
                    .specialization(Specialization.CARDIOLOGY)
                    .build();

            Doctor doctor3 = Doctor.builder()
                    .firstName("Jan")
                    .lastName("Dermatologowy")
                    .specialization(Specialization.DERMATOLOGY)
                    .build();

            doctorRepository.saveAll(List.of(doctor1, doctor2, doctor3));
        }

        if (patientRepository.count() == 0) {
            Patient patient1 = Patient.builder()
                    .firstName("Kuba")
                    .lastName("Kubowy")
                    .build();

            Patient patient2 = Patient.builder()
                    .firstName("Jakub")
                    .lastName("Jakubowy")
                    .build();

            Patient patient3 = Patient.builder()
                    .firstName("Kubix")
                    .lastName("Kubixowy")
                    .build();

            patientRepository.saveAll(List.of(patient1, patient2, patient3));
        }
    }

}
