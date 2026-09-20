package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.entity.Drug;
import com.grad.clinic.mapper.DrugMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DrugService {

    @Autowired
    private DrugMapper drugMapper;

    public PageResult<Drug> page(long current, long size, String name) {
        QueryWrapper<Drug> qw = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            qw.like("name", name);
        }
        qw.orderByAsc("id");
        Page<Drug> page = drugMapper.selectPage(new Page<>(current, size), qw);
        return PageResult.of(page);
    }

    public List<Drug> list() {
        return drugMapper.selectList(new QueryWrapper<Drug>().orderByAsc("id"));
    }

    public void save(Drug d) {
        drugMapper.insert(d);
    }

    public void update(Drug d) {
        drugMapper.updateById(d);
    }

    public void delete(Long id) {
        drugMapper.deleteById(id);
    }
}
