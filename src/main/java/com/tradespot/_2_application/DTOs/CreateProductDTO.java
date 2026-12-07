package com.tradespot._2_application.DTOs;

public record CreateProductDTO(
        String name,
        String description,
        double price
) { }
