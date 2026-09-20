package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.dto.AppointmentBookDTO;
import com.grad.clinic.entity.Appointment;
import com.grad.clinic.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/book")
    public Result<Appointment> book(@RequestBody AppointmentBookDTO dto) {
        AuthUtils.requireRole("PATIENT");
        return Result.ok(appointmentService.book(dto));
    }

    @GetMapping("/my")
    public Result<PageResult<Appointment>> my(@RequestParam(defaultValue = "1") long current,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) Integer status) {
        AuthUtils.requireRole("PATIENT");
        return Result.ok(appointmentService.my(current, size, status));
    }

    @GetMapping("/page")
    public Result<PageResult<Appointment>> page(@RequestParam(defaultValue = "1") long current,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long doctorId,
                                                @RequestParam(required = false) Long departmentId,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(required = false) String date,
                                                @RequestParam(required = false) String patientName) {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        return Result.ok(appointmentService.page(current, size, doctorId, departmentId, status, date, patientName));
    }

    @GetMapping("/today")
    public Result<List<Appointment>> today(@RequestParam(required = false) Long doctorId,
                                           @RequestParam(required = false) String date) {
        AuthUtils.requireRole("DOCTOR", "ADMIN");
        return Result.ok(appointmentService.todayQueue(doctorId, date));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        AuthUtils.requireRole("PATIENT");
        appointmentService.cancel(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        AuthUtils.requireRole("DOCTOR", "ADMIN");
        appointmentService.updateStatus(id, body.get("status"));
        return Result.ok();
    }
}
