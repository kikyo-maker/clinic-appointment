package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/page")
    public Result<PageResult<Doctor>> page(@RequestParam(defaultValue = "1") long current,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) Long departmentId) {
        return Result.ok(doctorService.page(current, size, name, departmentId));
    }

    @GetMapping("/list")
    public Result<List<Doctor>> list(@RequestParam(required = false) Long departmentId) {
        return Result.ok(doctorService.list(departmentId));
    }

    @GetMapping("/{id}")
    public Result<Doctor> getById(@PathVariable Long id) {
        return Result.ok(doctorService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Doctor d) {
        AuthUtils.requireRole("ADMIN");
        doctorService.save(d);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Doctor d) {
        AuthUtils.requireRole("ADMIN");
        doctorService.update(d);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN");
        doctorService.delete(id);
        return Result.ok();
    }
}
