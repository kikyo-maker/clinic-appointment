package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.entity.Department;
import com.grad.clinic.mapper.DepartmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    public PageResult<Department> page(long current, long size, String name, String category) {
        QueryWrapper<Department> qw = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            qw.like("name", name);
        }
        if (StringUtils.hasText(category)) {
            qw.eq("category", category);
        }
        qw.orderByAsc("id");
        Page<Department> page = departmentMapper.selectPage(new Page<>(current, size), qw);
        return PageResult.of(page);
    }

    public List<Department> list() {
        return departmentMapper.selectList(new QueryWrapper<Department>().orderByAsc("id"));
    }

    public void save(Department d) {
        departmentMapper.insert(d);
    }

    public void update(Department d) {
        departmentMapper.updateById(d);
    }

    public void delete(Long id) {
        departmentMapper.deleteById(id);
    }
}
