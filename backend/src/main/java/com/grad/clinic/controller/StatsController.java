package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.Result;
import com.grad.clinic.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        return Result.ok(statsService.dashboard());
    }

    @GetMapping("/charts")
    public Result<Map<String, Object>> charts() {
        AuthUtils.requireRole("ADMIN", "DOCTOR");
        return Result.ok(statsService.charts());
    }
}
