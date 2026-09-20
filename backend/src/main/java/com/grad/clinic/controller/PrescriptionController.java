package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.dto.PrescriptionCreateDTO;
import com.grad.clinic.entity.Payment;
import com.grad.clinic.entity.Prescription;
import com.grad.clinic.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescription")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    public Result<Prescription> create(@RequestBody PrescriptionCreateDTO dto) {
        AuthUtils.requireRole("DOCTOR", "ADMIN");
        return Result.ok(prescriptionService.create(dto));
    }

    @GetMapping("/page")
    public Result<PageResult<Prescription>> page(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Long patientId,
                                                 @RequestParam(required = false) Long doctorId,
                                                 @RequestParam(required = false) Integer status) {
        return Result.ok(prescriptionService.page(current, size, patientId, doctorId, status));
    }

    @GetMapping("/{id}")
    public Result<Prescription> detail(@PathVariable Long id) {
        return Result.ok(prescriptionService.detail(id));
    }

    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        prescriptionService.pay(id);
        return Result.ok();
    }

    @PutMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        prescriptionService.refund(id);
        return Result.ok();
    }

    @GetMapping("/payment/page")
    public Result<PageResult<Payment>> paymentPage(@RequestParam(defaultValue = "1") long current,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) Long patientId) {
        return Result.ok(prescriptionService.paymentPage(current, size, patientId));
    }
}
