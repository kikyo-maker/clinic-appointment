package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.dto.ScheduleBatchDTO;
import com.grad.clinic.entity.Schedule;
import com.grad.clinic.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/page")
    public Result<PageResult<Schedule>> page(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) Long doctorId,
                                             @RequestParam(required = false) Long departmentId,
                                             @RequestParam(required = false) String date) {
        return Result.ok(scheduleService.page(current, size, doctorId, departmentId, date));
    }

    @GetMapping("/list")
    public Result<List<Schedule>> list(@RequestParam(required = false) Long doctorId,
                                       @RequestParam(required = false) Long departmentId,
                                       @RequestParam(required = false) String startDate,
                                       @RequestParam(required = false) String endDate,
                                       @RequestParam(required = false) String period,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(scheduleService.list(doctorId, departmentId, startDate, endDate, period, status));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Schedule s) {
        AuthUtils.requireRole("ADMIN");
        scheduleService.save(s);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Schedule s) {
        AuthUtils.requireRole("ADMIN");
        scheduleService.update(s);
        return Result.ok();
    }

    @PostMapping("/batch")
    public Result<Map<String, Object>> batch(@RequestBody ScheduleBatchDTO dto) {
        AuthUtils.requireRole("ADMIN");
        int count = scheduleService.batch(dto);
        return Result.ok(java.util.Collections.singletonMap("count", count));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        AuthUtils.requireRole("ADMIN");
        scheduleService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN");
        scheduleService.delete(id);
        return Result.ok();
    }
}
