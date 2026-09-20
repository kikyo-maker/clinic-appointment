package com.grad.clinic.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PrescriptionCreateDTO {
    private Long appointmentId;
    private List<Item> items;

    @Data
    public static class Item {
        private Long drugId;
        private String drugName;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}
