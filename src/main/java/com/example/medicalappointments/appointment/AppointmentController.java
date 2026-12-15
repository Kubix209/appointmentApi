package com.example.medicalappointments.appointment;

import com.example.medicalappointments.appointment.dto.AppointmentDto;
import com.example.medicalappointments.appointment.dto.AppointmentSearchCriteria;
import com.example.medicalappointments.appointment.dto.CreateAppointmentCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    public List<AppointmentDto> findAll(@Valid @ModelAttribute AppointmentSearchCriteria criteria,
                                        @RequestParam(defaultValue = "dateTime") String sortBy,
                                        @RequestParam(defaultValue = "asc") String direction) {
        return appointmentService.findAll(criteria, sortBy, direction);
    }
}
