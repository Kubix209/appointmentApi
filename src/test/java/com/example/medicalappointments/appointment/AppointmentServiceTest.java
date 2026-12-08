package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.dto.AppointmentDto;
import com.example.medicalappointments.appointment.dto.AppointmentSearchCriteria;
import com.example.medicalappointments.appointment.dto.CreateAppointmentCommand;
import com.example.medicalappointments.appointment.model.Appointment;
import com.example.medicalappointments.appointment.validation.StartIntervalRule;
import com.example.medicalappointments.appointment.validation.WorkingBreakRule;
import com.example.medicalappointments.appointment.validation.WorkingDayRule;
import com.example.medicalappointments.appointment.validation.WorkingHourRule;
import com.example.medicalappointments.common.exception.*;
import com.example.medicalappointments.doctor.DoctorRepository;
import com.example.medicalappointments.doctor.model.Doctor;
import com.example.medicalappointments.doctor.model.Specialization;
import com.example.medicalappointments.patient.PatientRepository;
import com.example.medicalappointments.patient.model.Patient;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Sort;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceTest {

    private AppointmentService appointmentService;
    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PatientRepository patientRepository;
    @Captor
    private ArgumentCaptor<Appointment> appointmentCaptor;

    @BeforeEach
    void setAppointmentService() {
        appointmentService = new AppointmentService(
                appointmentRepository,
                doctorRepository,
                patientRepository,
                List.of(new WorkingDayRule(),
                        new WorkingHourRule(),
                        new WorkingBreakRule(),
                        new StartIntervalRule()));
    }

    @Test
    void testSave_HappyPath_ResultsInFamilyMedicineAppointmentBeingSavedAtWorkingHoursStart() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 0))
                .reason("Ból głowy")
                .build();

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(20)
                .reason(command.reason())
                .build();

        when(doctorRepository.findWithLockById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(patient.getId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentDto appointmentDto = appointmentService.save(command);

        verify(appointmentRepository).save(appointmentCaptor.capture());
        Appointment savedAppointment = appointmentCaptor.getValue();

        assertEquals(20, savedAppointment.getDurationMinutes());
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(command.reason(), savedAppointment.getReason());

        assertEquals(appointment.getId(), appointmentDto.id());
        assertEquals(appointment.getDoctor().getId(), appointmentDto.doctorId());
        assertEquals(appointment.getDoctor().getFirstName(), appointmentDto.doctorFirstName());
        assertEquals(appointment.getDoctor().getLastName(), appointmentDto.doctorLastName());
        assertEquals(appointment.getPatient().getId(), appointmentDto.patientId());
        assertEquals(appointment.getPatient().getFirstName(), appointmentDto.patientFirstName());
        assertEquals(appointment.getPatient().getLastName(), appointmentDto.patientLastName());
        assertEquals(appointment.getDateTime(), appointmentDto.dateTime());
        assertEquals(appointment.getDurationMinutes(), appointmentDto.durationMinutes());
        assertEquals(appointment.getReason(), appointmentDto.reason());
    }

    @Test
    void testSave_HappyPath_ResultsInSpecialistAppointmentBeingSavedAtWorkingHoursEnd() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.CARDIOLOGY)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(15, 30, 0, 0))
                .reason("Ból głowy")
                .build();

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(30)
                .reason(command.reason())
                .build();

        when(doctorRepository.findWithLockById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(patient.getId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentDto appointmentDto = appointmentService.save(command);

        verify(appointmentRepository).save(appointmentCaptor.capture());
        Appointment savedAppointment = appointmentCaptor.getValue();

        assertEquals(30, savedAppointment.getDurationMinutes());
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(command.reason(), savedAppointment.getReason());

        assertEquals(appointment.getId(), appointmentDto.id());
        assertEquals(appointment.getDoctor().getId(), appointmentDto.doctorId());
        assertEquals(appointment.getDoctor().getFirstName(), appointmentDto.doctorFirstName());
        assertEquals(appointment.getDoctor().getLastName(), appointmentDto.doctorLastName());
        assertEquals(appointment.getPatient().getId(), appointmentDto.patientId());
        assertEquals(appointment.getPatient().getFirstName(), appointmentDto.patientFirstName());
        assertEquals(appointment.getPatient().getLastName(), appointmentDto.patientLastName());
        assertEquals(appointment.getDateTime(), appointmentDto.dateTime());
        assertEquals(appointment.getDurationMinutes(), appointmentDto.durationMinutes());
        assertEquals(appointment.getReason(), appointmentDto.reason());
    }

    @Test
    void testSave_HappyPath_ResultsInAppointmentBeingSavedAtBreakStart() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(10, 40, 0, 0))
                .reason("Ból głowy")
                .build();

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(20)
                .reason(command.reason())
                .build();

        when(doctorRepository.findWithLockById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(patient.getId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentDto appointmentDto = appointmentService.save(command);

        verify(appointmentRepository).save(appointmentCaptor.capture());
        Appointment savedAppointment = appointmentCaptor.getValue();

        assertEquals(20, savedAppointment.getDurationMinutes());
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(command.reason(), savedAppointment.getReason());

        assertEquals(appointment.getId(), appointmentDto.id());
        assertEquals(appointment.getDoctor().getId(), appointmentDto.doctorId());
        assertEquals(appointment.getDoctor().getFirstName(), appointmentDto.doctorFirstName());
        assertEquals(appointment.getDoctor().getLastName(), appointmentDto.doctorLastName());
        assertEquals(appointment.getPatient().getId(), appointmentDto.patientId());
        assertEquals(appointment.getPatient().getFirstName(), appointmentDto.patientFirstName());
        assertEquals(appointment.getPatient().getLastName(), appointmentDto.patientLastName());
        assertEquals(appointment.getDateTime(), appointmentDto.dateTime());
        assertEquals(appointment.getDurationMinutes(), appointmentDto.durationMinutes());
        assertEquals(appointment.getReason(), appointmentDto.reason());
    }

    @Test
    void testSave_HappyPath_ResultsInAppointmentBeingSavedAtBreakEnd() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.CARDIOLOGY)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(11, 30, 0, 0))
                .reason("Ból głowy")
                .build();

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(30)
                .reason(command.reason())
                .build();

        when(doctorRepository.findWithLockById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(patient.getId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentDto appointmentDto = appointmentService.save(command);

        verify(appointmentRepository).save(appointmentCaptor.capture());
        Appointment savedAppointment = appointmentCaptor.getValue();

        assertEquals(30, savedAppointment.getDurationMinutes());
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(command.reason(), savedAppointment.getReason());

        assertEquals(appointment.getId(), appointmentDto.id());
        assertEquals(appointment.getDoctor().getId(), appointmentDto.doctorId());
        assertEquals(appointment.getDoctor().getFirstName(), appointmentDto.doctorFirstName());
        assertEquals(appointment.getDoctor().getLastName(), appointmentDto.doctorLastName());
        assertEquals(appointment.getPatient().getId(), appointmentDto.patientId());
        assertEquals(appointment.getPatient().getFirstName(), appointmentDto.patientFirstName());
        assertEquals(appointment.getPatient().getLastName(), appointmentDto.patientLastName());
        assertEquals(appointment.getDateTime(), appointmentDto.dateTime());
        assertEquals(appointment.getDurationMinutes(), appointmentDto.durationMinutes());
        assertEquals(appointment.getReason(), appointmentDto.reason());
    }

    @Test
    void testSave_HappyPath_ResultsInAppointmentBeingSavedAfterExistingAppointment() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        LocalDateTime dateTime = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(11, 50, 0, 0);

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(dateTime)
                .reason("Ból głowy")
                .build();

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(command.dateTime())
                .durationMinutes(20)
                .reason(command.reason())
                .build();

        Appointment existingAppointment = Appointment.builder()
                .id(99L)
                .doctor(doctor)
                .patient(patient)
                .dateTime(dateTime.minusMinutes(20))
                .durationMinutes(20)
                .reason(command.reason())
                .build();

        when(doctorRepository.findWithLockById(doctor.getId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(patient.getId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
                doctor,
                dateTime.minusMinutes(30),
                dateTime.plusMinutes(20)))
                .thenReturn(List.of(existingAppointment));
        when(appointmentRepository.findAllByPatientAndDateTimeGreaterThanAndDateTimeLessThan(
                patient,
                dateTime.minusMinutes(30),
                dateTime.plusMinutes(20)))
                .thenReturn(List.of(existingAppointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentDto appointmentDto = appointmentService.save(command);

        verify(appointmentRepository).save(appointmentCaptor.capture());
        Appointment savedAppointment = appointmentCaptor.getValue();

        assertEquals(20, savedAppointment.getDurationMinutes());
        assertEquals(command.doctorId(), savedAppointment.getDoctor().getId());
        assertEquals(command.patientId(), savedAppointment.getPatient().getId());
        assertEquals(command.dateTime(), savedAppointment.getDateTime());
        assertEquals(command.reason(), savedAppointment.getReason());

        assertEquals(appointment.getId(), appointmentDto.id());
        assertEquals(appointment.getDoctor().getId(), appointmentDto.doctorId());
        assertEquals(appointment.getDoctor().getFirstName(), appointmentDto.doctorFirstName());
        assertEquals(appointment.getDoctor().getLastName(), appointmentDto.doctorLastName());
        assertEquals(appointment.getPatient().getId(), appointmentDto.patientId());
        assertEquals(appointment.getPatient().getFirstName(), appointmentDto.patientFirstName());
        assertEquals(appointment.getPatient().getLastName(), appointmentDto.patientLastName());
        assertEquals(appointment.getDateTime(), appointmentDto.dateTime());
        assertEquals(appointment.getDurationMinutes(), appointmentDto.durationMinutes());
        assertEquals(appointment.getReason(), appointmentDto.reason());
    }

    @Test
    void testFindAll_HappyPath_ResultsInAppointmentDtosBeingReturned() {
        Doctor doctor1 = Doctor.builder()
                .id(1L)
                .firstName("Janusz")
                .lastName("Kowalik")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Doctor doctor2 = Doctor.builder()
                .id(2L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient1 = Patient.builder()
                .id(10L)
                .firstName("Janek")
                .lastName("Kowalewski")
                .build();

        Patient patient2 = Patient.builder()
                .id(11L)
                .firstName("Januszek")
                .lastName("Kowalikowski")
                .build();

        LocalDate date = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        Appointment appointment1 = Appointment.builder()
                .id(100L)
                .doctor(doctor1)
                .patient(patient1)
                .dateTime(date.atTime(8, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból głowy")
                .build();

        Appointment appointment2 = Appointment.builder()
                .id(101L)
                .doctor(doctor2)
                .patient(patient2)
                .dateTime(date.atTime(9, 0, 0, 0))
                .durationMinutes(20)
                .reason("Ból palca")
                .build();

        when(appointmentRepository.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of(appointment1, appointment2));

        AppointmentSearchCriteria criteria = new AppointmentSearchCriteria(
                null,
                null,
                null,
                null,
                null);

        List<AppointmentDto> appointmentDtos = appointmentService.findAll(
                criteria,
                "dateTime",
                "asc");

        assertEquals(2, appointmentDtos.size());

        AppointmentDto firstAppointmentDto = appointmentDtos.get(0);
        assertEquals(appointment1.getId(), firstAppointmentDto.id());
        assertEquals(appointment1.getDoctor().getId(), firstAppointmentDto.doctorId());
        assertEquals(appointment1.getDoctor().getFirstName(), firstAppointmentDto.doctorFirstName());
        assertEquals(appointment1.getDoctor().getLastName(), firstAppointmentDto.doctorLastName());
        assertEquals(appointment1.getPatient().getId(), firstAppointmentDto.patientId());
        assertEquals(appointment1.getPatient().getFirstName(), firstAppointmentDto.patientFirstName());
        assertEquals(appointment1.getPatient().getLastName(), firstAppointmentDto.patientLastName());
        assertEquals(appointment1.getDateTime(), firstAppointmentDto.dateTime());
        assertEquals(appointment1.getDurationMinutes(), firstAppointmentDto.durationMinutes());
        assertEquals(appointment1.getReason(), firstAppointmentDto.reason());

        AppointmentDto secondAppointmentDto = appointmentDtos.get(1);
        assertEquals(appointment2.getId(), secondAppointmentDto.id());
        assertEquals(appointment2.getDoctor().getId(), secondAppointmentDto.doctorId());
        assertEquals(appointment2.getDoctor().getFirstName(), secondAppointmentDto.doctorFirstName());
        assertEquals(appointment2.getDoctor().getLastName(), secondAppointmentDto.doctorLastName());
        assertEquals(appointment2.getPatient().getId(), secondAppointmentDto.patientId());
        assertEquals(appointment2.getPatient().getFirstName(), secondAppointmentDto.patientFirstName());
        assertEquals(appointment2.getPatient().getLastName(), secondAppointmentDto.patientLastName());
        assertEquals(appointment2.getDateTime(), secondAppointmentDto.dateTime());
        assertEquals(appointment2.getDurationMinutes(), secondAppointmentDto.durationMinutes());
        assertEquals(appointment2.getReason(), secondAppointmentDto.reason());

        verify(appointmentRepository).findAll(
                ArgumentMatchers.<Specification<Appointment>>any(),
                eq(Sort.by(Sort.Direction.ASC, "dateTime")));
    }

    @Test
    void testFindAll_HappyPath_ResultsInEmptyListBeingReturned() {
        when(appointmentRepository.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of());

        AppointmentSearchCriteria criteria = new AppointmentSearchCriteria(
                null,
                null,
                null,
                null,
                null);

        List<AppointmentDto> appointmentDtos = appointmentService.findAll(
                criteria,
                "dateTime",
                "asc");

        assertTrue(appointmentDtos.isEmpty());

        verify(appointmentRepository).findAll(
                ArgumentMatchers.<Specification<Appointment>>any(),
                eq(Sort.by(Sort.Direction.ASC, "dateTime")));
    }

    @Test
    void testSave_DoctorNotFound_EntityNotFoundException() {
        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(1L)
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository, patientRepository);

        assertEquals("Doctor with Id " + command.doctorId() + " does not exist", exception.getMessage());
    }

    @Test
    void testSave_PatientNotFound_EntityNotFoundException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(10L)
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Patient with Id " + command.patientId() + " does not exist", exception.getMessage());
    }

    @Test
    void testSave_Saturday_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.SATURDAY))
                        .atTime(8, 0, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working days", exception.getMessage());
    }

    @Test
    void testSave_Sunday_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.SUNDAY))
                        .atTime(8, 0, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working days", exception.getMessage());
    }

    @Test
    void testSave_BeforeWorkingHours_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(7, 50, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_EndsAfterWorkingHours_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(15, 50, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_AppointmentCrossesMidnight_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(23, 50, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_DuringBreak_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(11, 0, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_OverlappingBreakStart_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(10, 50, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_OverlappingBreakEnd_OutsideWorkingHoursException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(11, 20, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        OutsideWorkingHoursException exception = assertThrows(OutsideWorkingHoursException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must be scheduled within working hours", exception.getMessage());
    }

    @Test
    void testSave_InvalidMinute_InvalidAppointmentTimeException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 25, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        InvalidAppointmentTimeException exception = assertThrows(InvalidAppointmentTimeException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must start at a 10 minute interval", exception.getMessage());
    }

    @Test
    void testSave_InvalidSecond_InvalidAppointmentTimeException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 1, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        InvalidAppointmentTimeException exception = assertThrows(InvalidAppointmentTimeException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must start at a 10 minute interval", exception.getMessage());
    }

    @Test
    void testSave_InvalidNano_InvalidAppointmentTimeException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 1))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        InvalidAppointmentTimeException exception = assertThrows(InvalidAppointmentTimeException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment must start at a 10 minute interval", exception.getMessage());
    }

    @Test
    void testSave_BookingLimitExceeded_BookingLimitExceededException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDateTime.now().plusDays(31))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        BookingLimitExceededException exception = assertThrows(BookingLimitExceededException.class,
                () -> appointmentService.save(command));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Appointment cannot be booked more than 30 days in advance", exception.getMessage());
    }

    @Test
    void testSave_AppointmentNotInFuture_AppointmentNotInFutureException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .dateTime(LocalDate.now()
                        .with(TemporalAdjusters.previous(DayOfWeek.MONDAY))
                        .atTime(8, 0, 0, 0))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));

        AppointmentNotInFutureException exception = assertThrows(AppointmentNotInFutureException.class,
                () -> appointmentService.save(command));

        verify(appointmentRepository, never()).save(any());

        assertEquals("Appointment must be scheduled in the future", exception.getMessage());
    }

    @Test
    void testSave_DoctorConflict_AppointmentConflictException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient1 = Patient.builder()
                .id(10L)
                .build();

        Patient patient2 = Patient.builder()
                .id(11L)
                .build();

        LocalDateTime dateTime = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(8, 0, 0, 0);

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient1)
                .dateTime(dateTime)
                .durationMinutes(20)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient2.getId())
                .dateTime(dateTime)
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient2));
        when(appointmentRepository.findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
                doctor,
                command.dateTime().minusMinutes(30),
                command.dateTime().plusMinutes(20)))
                .thenReturn(List.of(appointment));

        AppointmentConflictException exception = assertThrows(AppointmentConflictException.class,
                () -> appointmentService.save(command));

        verify(appointmentRepository, never()).save(any());

        assertEquals("Doctor is not available at the selected time", exception.getMessage());
    }

    @Test
    void testSave_PatientConflict_AppointmentConflictException() {
        Doctor doctor1 = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Doctor doctor2 = Doctor.builder()
                .id(2L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient = Patient.builder()
                .id(10L)
                .build();

        LocalDateTime dateTime = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(8, 0, 0, 0);

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor1)
                .patient(patient)
                .dateTime(dateTime)
                .durationMinutes(20)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor2.getId())
                .patientId(patient.getId())
                .dateTime(dateTime)
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor2));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient));
        when(appointmentRepository.findAllByPatientAndDateTimeGreaterThanAndDateTimeLessThan(
                patient,
                command.dateTime().minusMinutes(30),
                command.dateTime().plusMinutes(20)))
                .thenReturn(List.of(appointment));

        AppointmentConflictException exception = assertThrows(AppointmentConflictException.class,
                () -> appointmentService.save(command));

        verify(appointmentRepository, never()).save(any());

        assertEquals("Patient is not available at the selected time", exception.getMessage());
    }

    @Test
    void testSave_OverlappingStart_AppointmentConflictException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient1 = Patient.builder()
                .id(10L)
                .build();

        Patient patient2 = Patient.builder()
                .id(11L)
                .build();

        LocalDateTime dateTime = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(8, 0, 0, 0);

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient1)
                .dateTime(dateTime)
                .durationMinutes(20)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient2.getId())
                .dateTime(dateTime.plusMinutes(10))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient2));
        when(appointmentRepository.findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
                doctor,
                command.dateTime().minusMinutes(30),
                command.dateTime().plusMinutes(20)))
                .thenReturn(List.of(appointment));

        AppointmentConflictException exception = assertThrows(AppointmentConflictException.class,
                () -> appointmentService.save(command));

        verify(appointmentRepository, never()).save(any());

        assertEquals("Doctor is not available at the selected time", exception.getMessage());
    }

    @Test
    void testSave_OverlappingEnd_AppointmentConflictException() {
        Doctor doctor = Doctor.builder()
                .id(1L)
                .specialization(Specialization.FAMILY_MEDICINE)
                .build();

        Patient patient1 = Patient.builder()
                .id(10L)
                .build();

        Patient patient2 = Patient.builder()
                .id(11L)
                .build();

        LocalDateTime dateTime = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(9, 0, 0, 0);

        Appointment appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient1)
                .dateTime(dateTime)
                .durationMinutes(20)
                .build();

        CreateAppointmentCommand command = CreateAppointmentCommand.builder()
                .doctorId(doctor.getId())
                .patientId(patient2.getId())
                .dateTime(dateTime.minusMinutes(10))
                .build();

        when(doctorRepository.findWithLockById(command.doctorId())).thenReturn(Optional.of(doctor));
        when(patientRepository.findWithLockById(command.patientId())).thenReturn(Optional.of(patient2));
        when(appointmentRepository.findAllByDoctorAndDateTimeGreaterThanAndDateTimeLessThan(
                doctor,
                command.dateTime().minusMinutes(30),
                command.dateTime().plusMinutes(20)))
                .thenReturn(List.of(appointment));

        AppointmentConflictException exception = assertThrows(AppointmentConflictException.class,
                () -> appointmentService.save(command));

        verify(appointmentRepository, never()).save(any());

        assertEquals("Doctor is not available at the selected time", exception.getMessage());
    }

    @Test
    void testFindAll_InvalidDateRange_InvalidDateRangeException() {
        LocalDateTime from = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0, 0, 0);

        LocalDateTime to = from.minusHours(1);

        AppointmentSearchCriteria criteria = new AppointmentSearchCriteria(
                null,
                null,
                from,
                to,
                null);

        InvalidDateRangeException exception = assertThrows(InvalidDateRangeException.class,
                () -> appointmentService.findAll(
                        criteria,
                        "dateTime",
                        "asc"));

        verifyNoInteractions(appointmentRepository);

        assertEquals("Start date must not be after end date", exception.getMessage());
    }
}
