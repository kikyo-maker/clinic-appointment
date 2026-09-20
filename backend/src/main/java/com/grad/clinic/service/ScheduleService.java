package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.dto.ScheduleBatchDTO;
import com.grad.clinic.entity.Department;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.Schedule;
import com.grad.clinic.mapper.DepartmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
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
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private DepartmentMapper departmentMapper;

    private void fillDoctorInfo(List<Schedule> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> docIds = list.stream().map(Schedule::getDoctorId).distinct().collect(Collectors.toList());
        Map<Long, Doctor> docMap = new HashMap<>();
        for (Doctor d : doctorMapper.selectBatchIds(docIds)) {
            docMap.put(d.getId(), d);
        }
        Map<Long, String> deptMap = new HashMap<>();
        for (Department dept : departmentMapper.selectBatchIds(
                docMap.values().stream().map(Doctor::getDepartmentId).distinct().collect(Collectors.toList()))) {
            deptMap.put(dept.getId(), dept.getName());
        }
        for (Schedule s : list) {
            Doctor d = docMap.get(s.getDoctorId());
            if (d != null) {
                s.setDoctorName(d.getName());
                s.setDoctorTitle(d.getTitle());
                s.setDepartmentId(d.getDepartmentId());
                s.setDepartmentName(deptMap.get(d.getDepartmentId()));
            }
        }
    }

    public PageResult<Schedule> page(long current, long size, Long doctorId, Long departmentId, String date) {
        List<Long> docIds = null;
        if (departmentId != null) {
            docIds = doctorMapper.selectList(new QueryWrapper<Doctor>().eq("department_id", departmentId))
                    .stream().map(Doctor::getId).collect(Collectors.toList());
            if (docIds.isEmpty()) {
                return PageResult.of(new ArrayList<>(), 0L, current, size);
            }
        }
        QueryWrapper<Schedule> qw = new QueryWrapper<>();
        if (doctorId != null) {
            qw.eq("doctor_id", doctorId);
        }
        if (docIds != null) {
            qw.in("doctor_id", docIds);
        }
        if (StringUtils.hasText(date)) {
            qw.eq("schedule_date", date);
        }
        qw.orderByAsc("schedule_date").orderByAsc("period");
        Page<Schedule> page = scheduleMapper.selectPage(new Page<>(current, size), qw);
        fillDoctorInfo(page.getRecords());
        return PageResult.of(page);
    }

    public List<Schedule> list(Long doctorId, Long departmentId, String startDate, String endDate, String period, Integer status) {
        List<Long> docIds = null;
        if (departmentId != null) {
            docIds = doctorMapper.selectList(new QueryWrapper<Doctor>().eq("department_id", departmentId))
                    .stream().map(Doctor::getId).collect(Collectors.toList());
            if (docIds.isEmpty()) {
                return new ArrayList<>();
            }
        }
        QueryWrapper<Schedule> qw = new QueryWrapper<>();
        if (doctorId != null) {
            qw.eq("doctor_id", doctorId);
        }
        if (docIds != null) {
            qw.in("doctor_id", docIds);
        }
        if (StringUtils.hasText(startDate)) {
            qw.ge("schedule_date", startDate);
        }
        if (StringUtils.hasText(endDate)) {
            qw.le("schedule_date", endDate);
        }
        if (StringUtils.hasText(period)) {
            qw.eq("period", period);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByAsc("schedule_date").orderByAsc("doctor_id").orderByAsc("period");
        List<Schedule> list = scheduleMapper.selectList(qw);
        fillDoctorInfo(list);
        return list;
    }

    public void save(Schedule s) {
        checkExists(s.getDoctorId(), s.getScheduleDate(), s.getPeriod(), null);
        if (s.getRemain() == null) {
            s.setRemain(s.getTotal());
        }
        scheduleMapper.insert(s);
    }

    public void update(Schedule s) {
        checkExists(s.getDoctorId(), s.getScheduleDate(), s.getPeriod(), s.getId());
        Schedule old = scheduleMapper.selectById(s.getId());
        if (old != null && s.getTotal() != null) {
            int booked = old.getTotal() - old.getRemain();
            if (s.getTotal() < booked) {
                throw new BusinessException("号源总数不能小于已预约数(" + booked + ")");
            }
            s.setRemain(s.getTotal() - booked);
        }
        scheduleMapper.updateById(s);
    }

    private void checkExists(Long doctorId, LocalDate date, String period, Long excludeId) {
        QueryWrapper<Schedule> qw = new QueryWrapper<Schedule>()
                .eq("doctor_id", doctorId)
                .eq("schedule_date", date)
                .eq("period", period)
                .eq("deleted", 0);
        if (excludeId != null) {
            qw.ne("id", excludeId);
        }
        if (scheduleMapper.selectCount(qw) > 0) {
            throw new BusinessException("该医生在该日期时段已排班");
        }
    }

    @Transactional
    public int batch(ScheduleBatchDTO dto) {
        if (dto.getDoctorId() == null || !StringUtils.hasText(dto.getStartDate()) || !StringUtils.hasText(dto.getEndDate())) {
            throw new BusinessException("参数不完整");
        }
        List<String> periods = dto.getPeriods() == null || dto.getPeriods().isEmpty()
                ? java.util.Arrays.asList("AM", "PM") : dto.getPeriods();
        int total = dto.getTotal() == null ? 20 : dto.getTotal();
        LocalDate start = LocalDate.parse(dto.getStartDate());
        LocalDate end = LocalDate.parse(dto.getEndDate());
        int count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            for (String p : periods) {
                QueryWrapper<Schedule> qw = new QueryWrapper<Schedule>()
                        .eq("doctor_id", dto.getDoctorId())
                        .eq("schedule_date", d)
                        .eq("period", p)
                        .eq("deleted", 0);
                if (scheduleMapper.selectCount(qw) == 0) {
                    Schedule s = new Schedule();
                    s.setDoctorId(dto.getDoctorId());
                    s.setScheduleDate(d);
                    s.setPeriod(p);
                    s.setTotal(total);
                    s.setRemain(total);
                    s.setStatus(1);
                    scheduleMapper.insert(s);
                    count++;
                }
            }
        }
        return count;
    }

    public void updateStatus(Long id, Integer status) {
        Schedule s = new Schedule();
        s.setId(id);
        s.setStatus(status);
        scheduleMapper.updateById(s);
    }

    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }
}
