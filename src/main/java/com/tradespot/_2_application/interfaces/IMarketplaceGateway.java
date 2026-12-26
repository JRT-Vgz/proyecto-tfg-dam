package com.tradespot._2_application.interfaces;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.Marketplace;

import java.util.Set;

public interface IMarketplaceGateway {
    void publish(Product product, Set<Marketplace> marketplaces);
    void unpublish(Product product, Set<Marketplace> marketplaces);
    void unpublishFromAll(Product product);
}