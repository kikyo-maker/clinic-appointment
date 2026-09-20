package com.grad.clinic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grad.clinic.common.BusinessException;
import com.grad.clinic.common.PageResult;
import com.grad.clinic.dto.PrescriptionCreateDTO;
import com.grad.clinic.entity.Appointment;
import com.grad.clinic.entity.Doctor;
import com.grad.clinic.entity.Patient;
import com.grad.clinic.entity.Payment;
import com.grad.clinic.entity.Prescription;
import com.grad.clinic.entity.PrescriptionItem;
import com.grad.clinic.mapper.AppointmentMapper;
import com.grad.clinic.mapper.DoctorMapper;
import com.grad.clinic.mapper.PatientMapper;
import com.grad.clinic.mapper.PaymentMapper;
import com.grad.clinic.mapper.PrescriptionItemMapper;
import com.grad.clinic.mapper.PrescriptionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;
    @Autowired
    private PrescriptionItemMapper itemMapper;
    @Autowired
    private AppointmentMapper appointmentMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private PaymentMapper paymentMapper;

    private void fillInfo(List<Prescription> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> pids = list.stream().map(Prescription::getPatientId).distinct().collect(Collectors.toList());
        List<Long> dids = list.stream().map(Prescription::getDoctorId).distinct().collect(Collectors.toList());
        Map<Long, String> pMap = new HashMap<>();
        for (Patient p : patientMapper.selectBatchIds(pids)) {
            pMap.put(p.getId(), p.getName());
        }
        Map<Long, String> dMap = new HashMap<>();
        for (Doctor d : doctorMapper.selectBatchIds(dids)) {
            dMap.put(d.getId(), d.getName());
        }
        for (Prescription rx : list) {
            rx.setPatientName(pMap.get(rx.getPatientId()));
            rx.setDoctorName(dMap.get(rx.getDoctorId()));
        }
    }

    @Transactional
    public Prescription create(PrescriptionCreateDTO dto) {
        if (dto.getAppointmentId() == null) {
            throw new BusinessException("请选择挂号记录");
        }
        Appointment a = appointmentMapper.selectById(dto.getAppointmentId());
        if (a == null) {
            throw new BusinessException("挂号记录不存在");
        }
        Long existing = prescriptionMapper.selectCount(new QueryWrapper<Prescription>()
                .eq("appointment_id", dto.getAppointmentId()));
        if (existing != null && existing > 0) {
            throw new BusinessException("该挂号已开过处方，请勿重复开具");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("请添加药品明细");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (PrescriptionCreateDTO.Item item : dto.getItems()) {
            BigDecimal qty = new BigDecimal(item.getQuantity() == null ? 1 : item.getQuantity());
            BigDecimal price = item.getUnitPrice() == null ? BigDecimal.ZERO : item.getUnitPrice();
            total = total.add(qty.multiply(price));
        }
        Prescription rx = new Prescription();
        rx.setAppointmentId(a.getId());
        rx.setPatientId(a.getPatientId());
        rx.setDoctorId(a.getDoctorId());
        rx.setTotalAmount(total);
        rx.setStatus(0);
        prescriptionMapper.insert(rx);
        for (PrescriptionCreateDTO.Item item : dto.getItems()) {
            PrescriptionItem pi = new PrescriptionItem();
            pi.setPrescriptionId(rx.getId());
            pi.setDrugId(item.getDrugId());
            pi.setDrugName(item.getDrugName());
            pi.setQuantity(item.getQuantity() == null ? 1 : item.getQuantity());
            pi.setUnitPrice(item.getUnitPrice() == null ? BigDecimal.ZERO : item.getUnitPrice());
            pi.setAmount(new BigDecimal(pi.getQuantity()).multiply(pi.getUnitPrice()));
            itemMapper.insert(pi);
        }
        return rx;
    }

    @Transactional
    public void pay(Long id) {
        Prescription rx = prescriptionMapper.selectById(id);
        if (rx == null) {
            throw new BusinessException("处方不存在");
        }
        if (rx.getStatus() != 0) {
            throw new BusinessException("当前状态不可缴费");
        }
        rx.setStatus(1);
        prescriptionMapper.updateById(rx);
        Payment p = new Payment();
        p.setPrescriptionId(rx.getId());
        p.setAppointmentId(rx.getAppointmentId());
        p.setPatientId(rx.getPatientId());
        p.setAmount(rx.getTotalAmount());
        p.setStatus(1);
        p.setPayTime(LocalDateTime.now());
        paymentMapper.insert(p);
    }

    @Transactional
    public void refund(Long id) {
        Prescription rx = prescriptionMapper.selectById(id);
        if (rx == null) {
            throw new BusinessException("处方不存在");
        }
        if (rx.getStatus() != 1) {
            throw new BusinessException("当前状态不可退费");
        }
        rx.setStatus(2);
        prescriptionMapper.updateById(rx);
        Payment p = paymentMapper.selectOne(new QueryWrapper<Payment>()
                .eq("prescription_id", rx.getId()).eq("status", 1).orderByDesc("id").last("LIMIT 1"));
        if (p != null) {
            p.setStatus(2);
            paymentMapper.updateById(p);
        }
    }

    public PageResult<Prescription> page(long current, long size, Long patientId, Long doctorId, Integer status) {
        QueryWrapper<Prescription> qw = new QueryWrapper<>();
        if (patientId != null) {
            qw.eq("patient_id", patientId);
        }
        if (doctorId != null) {
            qw.eq("doctor_id", doctorId);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");
        Page<Prescription> page = prescriptionMapper.selectPage(new Page<>(current, size), qw);
        fillInfo(page.getRecords());
        return PageResult.of(page);
    }

    public Prescription detail(Long id) {
        Prescription rx = prescriptionMapper.selectById(id);
        if (rx == null) {
            return null;
        }
        rx.setItems(itemMapper.selectList(new QueryWrapper<PrescriptionItem>()
                .eq("prescription_id", id).orderByAsc("id")));
        fillInfo(java.util.Collections.singletonList(rx));
        return rx;
    }

    public PageResult<Payment> paymentPage(long current, long size, Long patientId) {
        QueryWrapper<Payment> qw = new QueryWrapper<>();
        if (patientId != null) {
            qw.eq("patient_id", patientId);
        }
        qw.orderByDesc("create_time");
        Page<Payment> page = paymentMapper.selectPage(new Page<>(current, size), qw);
        for (Payment p : page.getRecords()) {
            Patient patient = patientMapper.selectById(p.getPatientId());
            if (patient != null) {
                p.setPatientName(patient.getName());
            }
        }
        return PageResult.of(page);
    }
}
