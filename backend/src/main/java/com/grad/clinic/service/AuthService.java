package com.grad.clinic.service;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.JwtUtil;
import com.grad.clinic.common.UserContext;
import com.grad.clinic.dto.LoginDTO;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.Patient;
import com.grad.clinic.entity.SysUser;
import com.grad.clinic.mapper.DoctorMapper;
import com.grad.clinic.mapper.PatientMapper;
import com.grad.clinic.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new QueryWrapper<SysUser>()
                .eq("username", dto.getUsername()).eq("deleted", 0));
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!SecureUtil.md5(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole(), user.getRealName());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", buildUserInfo(user));
        return data;
    }

    public Map<String, Object> info() {
        SysUser user = userMapper.selectById(UserContext.userId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return buildUserInfo(user);
    }

    private Map<String, Object> buildUserInfo(SysUser user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("role", user.getRole());
        info.put("realName", user.getRealName());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        Long doctorId = null;
        Long patientId = null;
        if ("DOCTOR".equals(user.getRole())) {
            Doctor doc = doctorMapper.selectOne(new QueryWrapper<Doctor>().eq("user_id", user.getId()).eq("deleted", 0));
            if (doc != null) {
                doctorId = doc.getId();
                info.put("doctorId", doctorId);
                info.put("departmentId", doc.getDepartmentId());
                info.put("title", doc.getTitle());
            }
        } else if ("PATIENT".equals(user.getRole())) {
            Patient p = patientMapper.selectOne(new QueryWrapper<Patient>().eq("user_id", user.getId()).eq("deleted", 0));
            if (p != null) {
                patientId = p.getId();
                info.put("patientId", patientId);
            }
        }
        info.put("doctorId", doctorId);
        info.put("patientId", patientId);
        return info;
    }
}
