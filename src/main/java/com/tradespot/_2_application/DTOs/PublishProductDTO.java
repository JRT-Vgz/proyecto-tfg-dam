package com.tradespot._2_application.DTOs;

import com.tradespot._1_domain.enums.Marketplace;
import java.util.Set;

public record PublishProductDTO(
        Long productId,
        Set<Marketplace> targetMarketplaces
) { }