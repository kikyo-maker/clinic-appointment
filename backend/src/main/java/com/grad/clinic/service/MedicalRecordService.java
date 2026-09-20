package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.UserContext;
import com.grad.clinic.entity.Appointment;
import com.grad.clinic.entity.Department;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.MedicalRecord;
import com.grad.clinic.entity.Patient;
import com.grad.clinic.mapper.AppointmentMapper;
import com.grad.clinic.mapper.DepartmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
import com.grad.clinic.mapper.MedicalRecordMapper;
import com.grad.clinic.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {

    @Autowired
    private MedicalRecordMapper recordMapper;
    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private DepartmentMapper departmentMapper;

    private void fillInfo(List<MedicalRecord> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> pids = list.stream().map(MedicalRecord::getPatientId).distinct().collect(Collectors.toList());
        List<Long> dids = list.stream().map(MedicalRecord::getDoctorId).distinct().collect(Collectors.toList());
        Map<Long, String> pMap = new HashMap<>();
        for (Patient p : patientMapper.selectBatchIds(pids)) {
            pMap.put(p.getId(), p.getName());
        }
        Map<Long, Doctor> dMap = new HashMap<>();
        for (Doctor d : doctorMapper.selectBatchIds(dids)) {
            dMap.put(d.getId(), d);
        }
        Map<Long, String> deptMap = new HashMap<>();
        for (Department dept : departmentMapper.selectBatchIds(
                dMap.values().stream().map(Doctor::getDepartmentId).distinct().collect(Collectors.toList()))) {
            deptMap.put(dept.getId(), dept.getName());
        }
        for (MedicalRecord r : list) {
            r.setPatientName(pMap.get(r.getPatientId()));
            Doctor d = dMap.get(r.getDoctorId());
            if (d != null) {
                r.setDoctorName(d.getName());
                r.setDepartmentName(deptMap.get(d.getDepartmentId()));
            }
            Appointment a = appointmentMapper.selectById(r.getAppointmentId());
            if (a != null) {
                r.setAppointmentDate(a.getAppointmentDate());
            }
        }
    }

    public void save(MedicalRecord r) {
        if (r.getAppointmentId() == null) {
            throw new BusinessException("请选择挂号记录");
        }
        Appointment a = appointmentMapper.selectById(r.getAppointmentId());
        if (a == null) {
            throw new BusinessException("挂号记录不存在");
        }
        Long count = recordMapper.selectCount(new QueryWrapper<MedicalRecord>()
                .eq("appointment_id", r.getAppointmentId()));
        if (count != null && count > 0) {
            throw new BusinessException("该挂号记录已存在病历，请勿重复填写");
        }
        r.setPatientId(a.getPatientId());
        r.setDoctorId(a.getDoctorId());
        recordMapper.insert(r);
        // 就诊完成后自动将状态置为已完成
        if (a.getStatus() == 1) {
            a.setStatus(2);
            appointmentMapper.updateById(a);
        }
    }

    public PageResult<MedicalRecord> page(long current, long size, Long patientId, Long doctorId, String patientName) {
        QueryWrapper<MedicalRecord> qw = new QueryWrapper<>();
        if (patientId != null) {
            qw.eq("patient_id", patientId);
        }
        if (doctorId != null) {
            qw.eq("doctor_id", doctorId);
        }
        if (StringUtils.hasText(patientName)) {
            List<Long> pids = patientMapper.selectList(new QueryWrapper<Patient>().like("name", patientName))
                    .stream().map(Patient::getId).collect(Collectors.toList());
            if (pids.isEmpty()) {
                return PageResult.of(new java.util.ArrayList<>(), 0L, current, size);
            }
            qw.in("patient_id", pids);
        }
        qw.orderByDesc("create_time");
        Page<MedicalRecord> page = recordMapper.selectPage(new Page<>(current, size), qw);
        fillInfo(page.getRecords());
        return PageResult.of(page);
    }

    public PageResult<MedicalRecord> my(long current, long size) {
        Patient p = patientMapper.selectOne(new QueryWrapper<Patient>()
                .eq("user_id", UserContext.userId()).eq("deleted", 0));
        if (p == null) {
            throw new BusinessException("未找到患者档案");
        }
        QueryWrapper<MedicalRecord> qw = new QueryWrapper<MedicalRecord>().eq("patient_id", p.getId())
                .orderByDesc("create_time");
        Page<MedicalRecord> page = recordMapper.selectPage(new Page<>(current, size), qw);
        fillInfo(page.getRecords());
        return PageResult.of(page);
    }

    public MedicalRecord getById(Long id) {
        MedicalRecord r = recordMapper.selectById(id);
        if (r != null) {
            fillInfo(java.util.Collections.singletonList(r));
        }
        return r;
    }
}
