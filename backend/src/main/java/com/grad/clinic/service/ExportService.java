package com.grad.clinic.service;

import com.grad.clinic.entity.Appointment;
import com.grad.clinic.entity.Drug;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;

@Service
public class ExportService {

    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private DrugService drugService;

    public void exportAppointments(HttpServletResponse response) throws Exception {
        List<Appointment> list = appointmentService.listAll();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("挂号记录");
            String[] headers = {"序号", "患者", "医生", "科室", "就诊日期", "时段", "排队号", "状态", "挂号费"};
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }
            String[] statusText = {"待就诊", "就诊中", "已完成", "已过号", "已取消"};
            int r = 1;
            for (Appointment a : list) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(a.getId());
                row.createCell(1).setCellValue(a.getPatientName() == null ? "" : a.getPatientName());
                row.createCell(2).setCellValue(a.getDoctorName() == null ? "" : a.getDoctorName());
                row.createCell(3).setCellValue(a.getDepartmentName() == null ? "" : a.getDepartmentName());
                row.createCell(4).setCellValue(a.getAppointmentDate() == null ? "" : a.getAppointmentDate().toString());
                row.createCell(5).setCellValue("AM".equals(a.getPeriod()) ? "上午" : "下午");
                row.createCell(6).setCellValue(a.getQueueNo() == null ? 0 : a.getQueueNo());
                int st = a.getStatus() == null ? 0 : a.getStatus();
                row.createCell(7).setCellValue(statusText[Math.max(0, Math.min(4, st))]);
                row.createCell(8).setCellValue(a.getFee() == null ? 0 : a.getFee().doubleValue());
            }
            write(response, wb, "挂号记录.xlsx");
        }
    }

    public void exportDrugs(HttpServletResponse response) throws Exception {
        List<Drug> list = drugService.list();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("药品清单");
            String[] headers = {"序号", "药品名称", "规格", "单位", "单价", "库存"};
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                head.createCell(i).setCellValue(headers[i]);
            }
            int r = 1;
            for (Drug d : list) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(d.getId());
                row.createCell(1).setCellValue(d.getName());
                row.createCell(2).setCellValue(d.getSpec() == null ? "" : d.getSpec());
                row.createCell(3).setCellValue(d.getUnit() == null ? "" : d.getUnit());
                row.createCell(4).setCellValue(d.getPrice() == null ? 0 : d.getPrice().doubleValue());
                row.createCell(5).setCellValue(d.getStock() == null ? 0 : d.getStock());
            }
            write(response, wb, "药品清单.xlsx");
        }
    }

    private void write(HttpServletResponse response, XSSFWorkbook wb, String filename) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(filename, "UTF-8"));
        try (OutputStream os = response.getOutputStream()) {
            wb.write(os);
            os.flush();
        }
    }
}
