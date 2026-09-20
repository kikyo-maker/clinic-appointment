package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.entity.MedicalRecord;
import com.grad.clinic.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/record")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService recordService;

    @PostMapping
    public Result<Void> save(@RequestBody MedicalRecord r) {
        AuthUtils.requireRole("DOCTOR", "ADMIN");
        recordService.save(r);
        return Result.ok();
    }

    @GetMapping("/page")
    public Result<PageResult<MedicalRecord>> page(@RequestParam(defaultValue = "1") long current,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long patientId,
                                                  @RequestParam(required = false) Long doctorId,
                                                  @RequestParam(required = false) String patientName) {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        return Result.ok(recordService.page(current, size, patientId, doctorId, patientName));
    }

    @GetMapping("/my")
    public Result<PageResult<MedicalRecord>> my(@RequestParam(defaultValue = "1") long current,
                                                @RequestParam(defaultValue = "10") long size) {
        AuthUtils.requireRole("PATIENT");
        return Result.ok(recordService.my(current, size));
    }

    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        return Result.ok(recordService.getById(id));
    }
}
