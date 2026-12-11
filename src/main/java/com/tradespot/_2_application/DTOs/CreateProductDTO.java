package com.tradespot._2_application.DTOs;

import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;

import java.util.List;

public record CreateProductDTO(
        String name,
        String description,
        double price,
        ProductCondition condition,
        ProductCategory category,
        List<String> imageUrls,
        boolean shippingAvailable,
        ShippingWeight shippingWeight
) { }
