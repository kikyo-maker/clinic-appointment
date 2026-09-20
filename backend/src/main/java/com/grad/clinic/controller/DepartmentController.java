package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.entity.Department;
import com.grad.clinic.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/page")
    public Result<PageResult<Department>> page(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String name,
                                               @RequestParam(required = false) String category) {
        return Result.ok(departmentService.page(current, size, name, category));
    }

    @GetMapping("/list")
    public Result<List<Department>> list() {
        return Result.ok(departmentService.list());
    }

    @PostMapping
    public Result<Void> save(@RequestBody Department d) {
        AuthUtils.requireRole("ADMIN");
        departmentService.save(d);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Department d) {
        AuthUtils.requireRole("ADMIN");
        departmentService.update(d);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN");
        departmentService.delete(id);
        return Result.ok();
    }
}
