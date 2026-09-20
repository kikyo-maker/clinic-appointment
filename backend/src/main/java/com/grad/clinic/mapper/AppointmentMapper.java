package com.grad.clinic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.grad.clinic.entity.Appointment;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface AppointmentMapper extends BaseMapper<Appointment> {

    @Select("SELECT d.name AS name, COUNT(a.id) AS value FROM appointment a " +
            "JOIN department d ON a.department_id = d.id " +
            "WHERE a.deleted = 0 AND a.status = 2 " +
            "GROUP BY d.id, d.name ORDER BY value DESC")
    List<Map<String, Object>> countByDepartment();

    @Select("SELECT DATE_FORMAT(a.create_time, '%m-%d') AS day, COUNT(a.id) AS cnt " +
            "FROM appointment a WHERE a.deleted = 0 " +
            "AND a.create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
            "GROUP BY DATE_FORMAT(a.create_time, '%m-%d') ORDER BY DATE_FORMAT(a.create_time, '%m-%d')")
    List<Map<String, Object>> last7DaysTrend();

    @Select("SELECT doc.name AS name, COUNT(a.id) AS value FROM appointment a " +
            "JOIN doctor doc ON a.doctor_id = doc.id " +
            "WHERE a.deleted = 0 AND a.status <> 4 " +
            "GROUP BY doc.id, doc.name ORDER BY value DESC LIMIT 10")
    List<Map<String, Object>> doctorWorkload();
}
