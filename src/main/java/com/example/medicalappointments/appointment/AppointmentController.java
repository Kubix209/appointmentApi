package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.dto.AppointmentDto;
import com.example.medicalappointments.appointment.dto.CreateAppointmentCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public AppointmentDto save(@Valid @RequestBody CreateAppointmentCommand command) {
        return appointmentService.save(command);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AppointmentDto> findAll(@RequestParam(required = false) Long doctorId,
                                        @RequestParam(required = false) Long patientId,
                                        @RequestParam(required = false) LocalDateTime from,
                                        @RequestParam(required = false) LocalDateTime to,
                                        @RequestParam(required = false) String reason,
                                        @RequestParam(defaultValue = "dateTime") String sortBy,
                                        @RequestParam(defaultValue = "asc") String direction) {
        return appointmentService.findAll(doctorId, patientId, from, to, reason, sortBy, direction);
    }
}
