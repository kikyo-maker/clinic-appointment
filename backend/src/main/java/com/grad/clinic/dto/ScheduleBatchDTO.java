package com.grad.clinic.dto;

import lombok.Data;

import java.util.List;

@Data
public class ScheduleBatchDTO {
    private Long doctorId;
    private String startDate;
    private String endDate;
    private List<String> periods;
    private Integer total;
}
