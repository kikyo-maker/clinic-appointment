package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @GetMapping("/appointments")
    public void appointments(HttpServletResponse response) throws Exception {
        AuthUtils.requireRole("ADMIN");
        exportService.exportAppointments(response);
    }

    @GetMapping("/drugs")
    public void drugs(HttpServletResponse response) throws Exception {
        AuthUtils.requireRole("ADMIN");
        exportService.exportDrugs(response);
    }
}
