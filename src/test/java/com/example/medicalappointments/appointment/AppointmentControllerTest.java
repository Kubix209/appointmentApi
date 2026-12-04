package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.dto.CreateAppointmentCommand;
import com.example.medicalappointments.appointment.model.Appointment;
import com.example.medicalappointments.doctor.DoctorRepository;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.doctor.model.Specialization;
import com.example.medicalappointments.patient.PatientRepository;
import com.example.medicalappointments.patient.model.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private PatientRepository patientRepository;

    @BeforeEach
    void cleanDatabase() {
        appointmentRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
    }

    @Test
    void testSave_HappyPath_ResultsInFamilyMedicineAppointmentBeingCreated() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder()
                .firstName("Janek")
                .lastName("Kowalik")
                .build());

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor.getId())
                .patientId(savedPatient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.doctorId").value(command.doctorId()))
                .andExpect(jsonPath("$.doctorFirstName").value(savedDoctor.getFirstName()))
                .andExpect(jsonPath("$.doctorLastName").value(savedDoctor.getLastName()))
                .andExpect(jsonPath("$.patientId").value(command.patientId()))
                .andExpect(jsonPath("$.patientFirstName").value(savedPatient.getFirstName()))
                .andExpect(jsonPath("$.patientLastName").value(savedPatient.getLastName()))
                .andExpect(jsonPath("$.dateTime").value(command.dateTime().format(DateTimeFormatter.ISO_DATE_TIME)))
                .andExpect(jsonPath("$.durationMinutes").value(20))
                .andExpect(jsonPath("$.reason").value(command.reason()));

        List<Appointment> appointments = appointmentRepository.findAll();
        assertEquals(1, appointments.size());
        Appointment savedAppointment = appointments.get(0);
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(20, savedAppointment.getDurationMinutes());
        assertEquals(command.reason(), savedAppointment.getReason());
    }

    @Test
    void testSave_HappyPath_ResultsInSpecialistAppointmentBeingCreated() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.CARDIOLOGY)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder()
                .firstName("Janek")
                .lastName("Kowalik")
                .build());

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor.getId())
                .patientId(savedPatient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(15, 30, 0, 0))
                .reason("Ból w klatce piersiowej")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.doctorId").value(command.doctorId()))
                .andExpect(jsonPath("$.doctorFirstName").value(savedDoctor.getFirstName()))
                .andExpect(jsonPath("$.doctorLastName").value(savedDoctor.getLastName()))
                .andExpect(jsonPath("$.patientId").value(command.patientId()))
                .andExpect(jsonPath("$.patientFirstName").value(savedPatient.getFirstName()))
                .andExpect(jsonPath("$.patientLastName").value(savedPatient.getLastName()))
                .andExpect(jsonPath("$.dateTime").value(command.dateTime().format(DateTimeFormatter.ISO_DATE_TIME)))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.reason").value(command.reason()));

        List<Appointment> appointments = appointmentRepository.findAll();
        assertEquals(1, appointments.size());
        Appointment savedAppointment = appointments.get(0);
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(30, savedAppointment.getDurationMinutes());
        assertEquals(command.reason(), savedAppointment.getReason());
    }

    @Test
    void testSave_HappyPath_ResultsInAppointmentBeingCreatedBetweenExistingAppointments() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder()
                .firstName("Janek")
                .lastName("Kowalik")
                .build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment existingAppointment1 = Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(15, 40, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment existingAppointment2 = Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(15, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        appointmentRepository.saveAll(List.of(existingAppointment1, existingAppointment2));

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor.getId())
                .patientId(savedPatient.getId())
                .dateTime(date.atTime(15, 20, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.doctorId").value(command.doctorId()))
                .andExpect(jsonPath("$.doctorFirstName").value(savedDoctor.getFirstName()))
                .andExpect(jsonPath("$.doctorLastName").value(savedDoctor.getLastName()))
                .andExpect(jsonPath("$.patientId").value(command.patientId()))
                .andExpect(jsonPath("$.patientFirstName").value(savedPatient.getFirstName()))
                .andExpect(jsonPath("$.patientLastName").value(savedPatient.getLastName()))
                .andExpect(jsonPath("$.dateTime").value(command.dateTime().format(DateTimeFormatter.ISO_DATE_TIME)))
                .andExpect(jsonPath("$.durationMinutes").value(20))
                .andExpect(jsonPath("$.reason").value(command.reason()));

        assertEquals(3, appointmentRepository.count());
    }

    @Test
    void testSave_withEmptyCommand_resultsInBadRequest() throws Exception {
        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(null)
                .patientId(null)
                .dateTime(null)
                .reason(null)
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[*].field",
                        containsInAnyOrder("doctorId", "patientId", "dateTime", "reason")))
                .andExpect(jsonPath("$.violations[*].message",
                        containsInAnyOrder("NULL_VALUE", "NULL_VALUE", "NULL_VALUE", "BLANK_VALUE")));

        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void testSave_withInvalidCommandValues_resultsInBadRequest() throws Exception {
        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(-1L)
                .patientId(-2L)
                .dateTime(LocalDate.now().minusDays(1)
                        .atTime(8, 0, 0, 0))
                .reason(" ")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[*].field",
                        containsInAnyOrder("doctorId", "patientId", "dateTime", "reason", "reason")))
                .andExpect(jsonPath("$.violations[*].message",
                        containsInAnyOrder("NON_POSITIVE_VALUE", "NON_POSITIVE_VALUE",
                                "DATE_NOT_IN_FUTURE", "BLANK_VALUE", "INVALID_LENGTH")));

        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void testSave_withTooLongReason_resultsInBadRequest() throws Exception {
        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(1L)
                .patientId(2L)
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 0))
                .reason("a".repeat(256))
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations", hasSize(1)))
                .andExpect(jsonPath("$.violations[0].field").value("reason"))
                .andExpect(jsonPath("$.violations[0].message").value("INVALID_LENGTH"));

        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void testSave_withNonExistingDoctorId_resultsInNotFound() throws Exception {
        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(67L)
                .patientId(1L)
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Doctor with Id " + command.doctorId() + " does not exist"));

        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void testSave_withDoctorDateUnavailable_resultsInConflict() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder().build());
        Patient savedPatient2 = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor.getId())
                .patientId(savedPatient2.getId())
                .dateTime(date.atTime(8, 10, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Doctor is not available at the selected time"));

        assertEquals(1, appointmentRepository.count());
    }

    @Test
    void testSave_withPatientDateUnavailable_resultsInConflict() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.CARDIOLOGY)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(30)
                .reason("Ból głowy")
                .build());

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor2.getId())
                .patientId(savedPatient.getId())
                .dateTime(date.atTime(8, 20, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Patient is not available at the selected time"));

        assertEquals(1, appointmentRepository.count());
    }

    @Test
    void testSave_withAppointmentOutsideWorkingHours_resultsInUnprocessableContent() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(savedDoctor.getId())
                .patientId(savedPatient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(15, 50, 0, 0))
                .reason("Ból głowy")
                .build();

        String requestBody = objectMapper.writeValueAsString(command);

        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.message")
                        .value("Appointment must be scheduled within working hours"));

        assertEquals(0, appointmentRepository.count());
    }

    @Test
    void testFindAll_HappyPath_ResultsInAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder()
                .firstName("Janek")
                .lastName("Kowalik")
                .build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .firstName("Adam")
                .lastName("Nowak")
                .specialization(Specialization.DERMATOLOGY)
                .build());

        Patient savedPatient2 = patientRepository.save(Patient.builder()
                .firstName("Marek")
                .lastName("Wiśniewski")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient2)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(30)
                .reason("Wysypka")
                .build());

        mockMvc.perform(get("/appointments"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[0].durationMinutes").value(30))
                .andExpect(jsonPath("$[1].id").value(savedAppointment1.getId()))
                .andExpect(jsonPath("$[1].durationMinutes").value(20));
    }

    @Test
    void testFindAll_HappyPath_ResultsInEmptyListBeingReturned() throws Exception {
        mockMvc.perform(get("/appointments"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testFindAll_withDoctorId_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder().build());

        Patient savedPatient2 = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient1)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment3 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient2)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("doctorId", savedDoctor1.getId().toString()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment1.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment3.getId()));
    }

    @Test
    void testFindAll_withPatientId_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder().build());

        Patient savedPatient2 = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient2)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment3 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient1)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("patientId", savedPatient1.getId().toString()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment1.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment3.getId()));
    }

    @Test
    void testFindAll_withReason_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Kontrola okresowa")
                .build());

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment3 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ponowna KONTROLA")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("reason", "kOnTrOl"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment1.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment3.getId()));
    }

    @Test
    void testFindAll_withFrom_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment3 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("from", date.atTime(9, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment3.getId()));
    }

    @Test
    void testFindAll_withTo_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("to", date.atTime(9, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment1.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment2.getId()));
    }

    @Test
    void testFindAll_withAllFilters_resultsInFilteredAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder().build());

        Patient savedPatient2 = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment appointment2 = Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient1)
                .dateTime(date.atTime(9, 30, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment appointment3 = Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient2)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment appointment4 = Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment appointment5 = Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(13, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment appointment6 = Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient1)
                .dateTime(date.atTime(10, 30, 0, 0))
                .durationMinutes(20)
                .reason("Wysypka")
                .build();

        appointmentRepository.saveAll(List.of(
                appointment2,
                appointment3,
                appointment4,
                appointment5,
                appointment6));

        mockMvc.perform(get("/appointments")
                        .param("doctorId", savedDoctor1.getId().toString())
                        .param("patientId", savedPatient1.getId().toString())
                        .param("from", date.atTime(9, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .param("to", date.atTime(12, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .param("reason", "Ból głowy"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment1.getId()));
    }

    @Test
    void testFindAll_withDoctorLastNameAsc_resultsInSortedAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .lastName("Nowak")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("sortBy", "doctorLastName")
                        .param("direction", "asc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment1.getId()));
    }

    @Test
    void testFindAll_withPatientLastNameDesc_resultsInSortedAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient1 = patientRepository.save(Patient.builder()
                .lastName("Kowalski")
                .build());

        Patient savedPatient2 = patientRepository.save(Patient.builder()
                .lastName("Nowak")
                .build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient2)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("sortBy", "patientLastName")
                        .param("direction", "desc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment1.getId()));
    }

    @Test
    void testFindAll_withDateTimeDesc_resultsInSortedAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor)
                .patient(savedPatient)
                .dateTime(date.atTime(10, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("sortBy", "dateTime")
                        .param("direction", "desc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment1.getId()));
    }

    @Test
    void testFindAll_withDurationMinutesAsc_resultsInSortedAppointmentsBeingReturned() throws Exception {
        Doctor savedDoctor1 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.CARDIOLOGY)
                .build());

        Doctor savedDoctor2 = doctorRepository.save(Doctor.builder()
                .specialization(Specialization.FAMILY_MEDICINE)
                .build());

        Patient savedPatient = patientRepository.save(Patient.builder().build());

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment savedAppointment1 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor1)
                .patient(savedPatient)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(30)
                .reason("Ból w klatce piersiowej")
                .build());

        Appointment savedAppointment2 = appointmentRepository.save(Appointment.builder()
                .doctor(savedDoctor2)
                .patient(savedPatient)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build());

        mockMvc.perform(get("/appointments")
                        .param("sortBy", "durationMinutes")
                        .param("direction", "asc"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(savedAppointment2.getId()))
                .andExpect(jsonPath("$[1].id").value(savedAppointment1.getId()));
    }

    @Test
    void testFindAll_withInvalidSortField_resultsInBadRequest() throws Exception {
        mockMvc.perform(get("/appointments")
                        .param("sortBy", "reason"))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid sort field: reason"));
    }

    @Test
    void testFindAll_withInvalidSortDirection_resultsInBadRequest() throws Exception {
        mockMvc.perform(get("/appointments")
                        .param("sortBy", "dateTime")
                        .param("direction", "abc"))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid sort direction: abc"));
    }

    @Test
    void testFindAll_withInvalidDateRange_resultsInBadRequest() throws Exception {
        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        mockMvc.perform(get("/appointments")
                        .param("from", date.atTime(10, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .param("to", date.atTime(8, 0, 0, 0)
                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Start date must not be after end date"));
    }
}