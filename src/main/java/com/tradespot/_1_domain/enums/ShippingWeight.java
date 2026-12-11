package com.tradespot._1_domain.enums;

import lombok.Getter;

@Getter
public enum ShippingWeight {
    UP_TO_1_KG("0 - 1 kg"),
    FROM_1_TO_2_KG("1 - 2 kg"),
    FROM_2_TO_5_KG("2 - 5 kg"),
    FROM_5_TO_10_KG("5 - 10 kg"),
    FROM_10_TO_20_KG("10 - 20 kg"),
    FROM_20_TO_30_KG("20 - 30 kg");

    private final String label;

    ShippingWeight(String label) {
        this.label = label;
    }
}