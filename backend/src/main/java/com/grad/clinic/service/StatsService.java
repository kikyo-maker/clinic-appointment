package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.grad.clinic.entity.Appointment;
import com.grad.clinic.entity.Department;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.Patient;
import com.grad.clinic.mapper.AppointmentMapper;
import com.grad.clinic.mapper.DepartmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
import com.grad.clinic.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;

    public Map<String, Object> dashboard() {
        Map<String, Object> map = new HashMap<>();
        map.put("departmentCount", departmentMapper.selectCount(null));
        map.put("doctorCount", doctorMapper.selectCount(null));
        map.put("patientCount", patientMapper.selectCount(null));
        map.put("totalAppointments", appointmentMapper.selectCount(null));
        map.put("todayAppointments", appointmentMapper.selectCount(new QueryWrapper<Appointment>()
                .eq("appointment_date", LocalDate.now()).ne("status", 4)));
        map.put("waitingCount", appointmentMapper.selectCount(new QueryWrapper<Appointment>()
                .eq("status", 0)));
        return map;
    }

    public Map<String, Object> charts() {
        Map<String, Object> map = new HashMap<>();
        map.put("deptVisits", appointmentMapper.countByDepartment());
        map.put("doctorWorkload", appointmentMapper.doctorWorkload());

        // 近7天预约趋势，补齐缺失日期
        Map<String, Long> dayMap = new HashMap<>();
        for (Map<String, Object> row : appointmentMapper.last7DaysTrend()) {
            Object day = row.get("day");
            Object cnt = row.get("cnt");
            dayMap.put(day == null ? "" : day.toString(), cnt == null ? 0L : ((Number) cnt).longValue());
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            String day = LocalDate.now().minusDays(i).format(fmt);
            Map<String, Object> item = new HashMap<>();
            item.put("day", day);
            item.put("cnt", dayMap.getOrDefault(day, 0L));
            trend.add(item);
        }
        map.put("trend", trend);
        return map;
    }
}
