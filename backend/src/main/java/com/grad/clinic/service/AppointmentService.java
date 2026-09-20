package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.common.UserContext;
import com.grad.clinic.dto.AppointmentBookDTO;
import com.grad.clinic.entity.Appointment;
import com.grad.clinic.entity.Department;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.Patient;
import com.grad.clinic.entity.Schedule;
import com.grad.clinic.mapper.AppointmentMapper;
import com.grad.clinic.mapper.DepartmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
import com.grad.clinic.mapper.PatientMapper;
import com.grad.clinic.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private DepartmentMapper departmentMapper;

    private Patient currentPatient() {
        Patient p = patientMapper.selectOne(new QueryWrapper<Patient>()
                .eq("user_id", UserContext.userId()).eq("deleted", 0));
        if (p == null) {
            throw new BusinessException("未找到患者档案");
        }
        return p;
    }

    private Long currentDoctorId() {
        Doctor d = doctorMapper.selectOne(new QueryWrapper<Doctor>()
                .eq("user_id", UserContext.userId()).eq("deleted", 0));
        if (d == null) {
            throw new BusinessException("未找到医生档案");
        }
        return d.getId();
    }

    private void fillInfo(List<Appointment> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> pids = list.stream().map(Appointment::getPatientId).distinct().collect(Collectors.toList());
        List<Long> dids = list.stream().map(Appointment::getDoctorId).distinct().collect(Collectors.toList());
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
        for (Appointment a : list) {
            a.setPatientName(pMap.get(a.getPatientId()));
            Doctor d = dMap.get(a.getDoctorId());
            if (d != null) {
                a.setDoctorName(d.getName());
                a.setDoctorTitle(d.getTitle());
                a.setDepartmentName(deptMap.get(d.getDepartmentId()));
            }
        }
    }

    @Transactional
    public Appointment book(AppointmentBookDTO dto) {
        if (dto.getScheduleId() == null) {
            throw new BusinessException("请选择排班");
        }
        Schedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        if (schedule == null || schedule.getStatus() == null || schedule.getStatus() != 1) {
            throw new BusinessException("该排班不可预约");
        }
        Patient patient = currentPatient();
        Doctor doctor = doctorMapper.selectById(schedule.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        // 同一患者同一时段不能重复预约
        Long dup = appointmentMapper.selectCount(new QueryWrapper<Appointment>()
                .eq("patient_id", patient.getId())
                .eq("appointment_date", schedule.getScheduleDate())
                .eq("period", schedule.getPeriod())
                .ne("status", 4));
        if (dup != null && dup > 0) {
            throw new BusinessException("您在该时段已有预约，请勿重复预约");
        }
        // 号源并发扣减：原子 UPDATE，影响行数为 0 即无号
        int affected = scheduleMapper.decreaseRemain(schedule.getId());
        if (affected == 0) {
            throw new BusinessException("号源不足，预约失败");
        }
        // 生成排队序号
        Appointment last = appointmentMapper.selectOne(new QueryWrapper<Appointment>()
                .eq("schedule_id", schedule.getId()).orderByDesc("queue_no").last("LIMIT 1"));
        int queueNo = (last == null || last.getQueueNo() == null) ? 1 : last.getQueueNo() + 1;

        Appointment a = new Appointment();
        a.setPatientId(patient.getId());
        a.setDoctorId(doctor.getId());
        a.setDepartmentId(doctor.getDepartmentId());
        a.setScheduleId(schedule.getId());
        a.setAppointmentDate(schedule.getScheduleDate());
        a.setPeriod(schedule.getPeriod());
        a.setQueueNo(queueNo);
        a.setStatus(0);
        a.setFee(doctor.getRegFee());
        appointmentMapper.insert(a);
        fillInfo(java.util.Collections.singletonList(a));
        return a;
    }

    @Transactional
    public void cancel(Long id) {
        Appointment a = appointmentMapper.selectById(id);
        if (a == null) {
            throw new BusinessException("挂号记录不存在");
        }
        Patient p = currentPatient();
        if (!p.getId().equals(a.getPatientId())) {
            throw new BusinessException(403, "只能取消本人的预约");
        }
        if (a.getStatus() != 0) {
            throw new BusinessException("当前状态不可取消");
        }
        a.setStatus(4);
        appointmentMapper.updateById(a);
        if (a.getScheduleId() != null) {
            scheduleMapper.increaseRemain(a.getScheduleId());
        }
    }

    public void updateStatus(Long id, Integer status) {
        Appointment a = appointmentMapper.selectById(id);
        if (a == null) {
            throw new BusinessException("挂号记录不存在");
        }
        if (a.getStatus() == null || a.getStatus() == 4) {
            throw new BusinessException("已取消的挂号不能操作");
        }
        // 叫号状态机校验：0待就诊 1就诊中 2已完成 3已过号
        boolean valid;
        switch (a.getStatus()) {
            case 0:
                valid = status == 1 || status == 3;
                break;
            case 1:
                valid = status == 2 || status == 3;
                break;
            case 2:
                valid = false; // 已完成是终态
                break;
            case 3:
                valid = status == 1; // 过号可重新叫号
                break;
            default:
                valid = false;
        }
        if (!valid) {
            throw new BusinessException("非法的状态流转");
        }
        a.setStatus(status);
        appointmentMapper.updateById(a);
    }

    public PageResult<Appointment> my(long current, long size, Integer status) {
        Patient p = currentPatient();
        QueryWrapper<Appointment> qw = new QueryWrapper<Appointment>()
                .eq("patient_id", p.getId());
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");
        Page<Appointment> page = appointmentMapper.selectPage(new Page<>(current, size), qw);
        fillInfo(page.getRecords());
        return PageResult.of(page);
    }

    public PageResult<Appointment> page(long current, long size, Long doctorId, Long departmentId, Integer status, String date, String patientName) {
        QueryWrapper<Appointment> qw = new QueryWrapper<>();
        if (doctorId != null) {
            qw.eq("doctor_id", doctorId);
        }
        if (departmentId != null) {
            qw.eq("department_id", departmentId);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(date)) {
            qw.eq("appointment_date", date);
        }
        if (StringUtils.hasText(patientName)) {
            List<Long> pids = patientMapper.selectList(new QueryWrapper<Patient>().like("name", patientName))
                    .stream().map(Patient::getId).collect(Collectors.toList());
            if (pids.isEmpty()) {
                return PageResult.of(new ArrayList<>(), 0L, current, size);
            }
            qw.in("patient_id", pids);
        }
        qw.orderByDesc("create_time");
        Page<Appointment> page = appointmentMapper.selectPage(new Page<>(current, size), qw);
        fillInfo(page.getRecords());
        return PageResult.of(page);
    }

    public List<Appointment> listAll() {
        List<Appointment> list = appointmentMapper.selectList(new QueryWrapper<Appointment>().orderByDesc("create_time"));
        fillInfo(list);
        return list;
    }

    public List<Appointment> todayQueue(Long doctorId, String date) {
        Long did = doctorId != null ? doctorId : currentDoctorId();
        LocalDate d = StringUtils.hasText(date) ? LocalDate.parse(date) : LocalDate.now();
        QueryWrapper<Appointment> qw = new QueryWrapper<Appointment>()
                .eq("doctor_id", did)
                .eq("appointment_date", d)
                .ne("status", 4)
                .orderByAsc("queue_no");
        List<Appointment> list = appointmentMapper.selectList(qw);
        fillInfo(list);
        return list;
    }
}
