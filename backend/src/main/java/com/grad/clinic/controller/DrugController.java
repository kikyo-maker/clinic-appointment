package com.grad.clinic.controller;

import com.grad.clinic.common.AuthUtils;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.Result;
import com.grad.clinic.entity.Drug;
import com.grad.clinic.service.DrugService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drug")
public class DrugController {

    @Autowired
    private DrugService drugService;

    @GetMapping("/page")
    public Result<PageResult<Drug>> page(@RequestParam(defaultValue = "1") long current,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String name) {
        return Result.ok(drugService.page(current, size, name));
    }

    @GetMapping("/list")
    public Result<List<Drug>> list() {
        return Result.ok(drugService.list());
    }

    @PostMapping
    public Result<Void> save(@RequestBody Drug d) {
        AuthUtils.requireRole("ADMIN");
        drugService.save(d);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Drug d) {
        AuthUtils.requireRole("ADMIN");
        drugService.update(d);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthUtils.requireRole("ADMIN");
        drugService.delete(id);
        return Result.ok();
    }
}
