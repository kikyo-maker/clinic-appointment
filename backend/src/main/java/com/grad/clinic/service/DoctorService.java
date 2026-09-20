package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.entity.Department;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.mapper.DepartmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private DepartmentMapper departmentMapper;

    private void fillDepartmentName(List<Doctor> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(Doctor::getDepartmentId).distinct().collect(Collectors.toList());
        Map<Long, String> map = new HashMap<>();
        for (Department d : departmentMapper.selectBatchIds(ids)) {
            map.put(d.getId(), d.getName());
        }
        for (Doctor doc : list) {
            doc.setDepartmentName(map.get(doc.getDepartmentId()));
        }
    }

    public PageResult<Doctor> page(long current, long size, String name, Long departmentId) {
        QueryWrapper<Doctor> qw = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            qw.like("name", name);
        }
        if (departmentId != null) {
            qw.eq("department_id", departmentId);
        }
        qw.orderByAsc("id");
        Page<Doctor> page = doctorMapper.selectPage(new Page<>(current, size), qw);
        fillDepartmentName(page.getRecords());
        return PageResult.of(page);
    }

    public List<Doctor> list(Long departmentId) {
        QueryWrapper<Doctor> qw = new QueryWrapper<>();
        if (departmentId != null) {
            qw.eq("department_id", departmentId);
        }
        qw.orderByAsc("id");
        List<Doctor> list = doctorMapper.selectList(qw);
        fillDepartmentName(list);
        return list;
    }

    public Doctor getById(Long id) {
        Doctor doc = doctorMapper.selectById(id);
        if (doc != null) {
            fillDepartmentName(java.util.Collections.singletonList(doc));
        }
        return doc;
    }

    public void save(Doctor d) {
        doctorMapper.insert(d);
    }

    public void update(Doctor d) {
        doctorMapper.updateById(d);
    }

    public void delete(Long id) {
        doctorMapper.deleteById(id);
    }
}
