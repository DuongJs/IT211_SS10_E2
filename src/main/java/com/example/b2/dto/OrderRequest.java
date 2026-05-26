package com.example.b2.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Long userId;
    private Double totalAmount;
}

