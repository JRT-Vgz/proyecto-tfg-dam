package com.tradespot._3_interface_adapters.mappers.persistenceMappers;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._3_interface_adapters.mappers.interfaces.IPersistenceMapper;
import com.tradespot._3_interface_adapters.persistence.models.ProductModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;

public class ProductPersistenceMapper implements IPersistenceMapper<Product, ProductModel> {

    @Override
    public ProductModel toModel(Product product) {
        if (product == null) {
            return null;
        }

        return new ProductModel(
                product.getId(),
                product.getStatus(),
                product.getName(),
                product.getDescription(),
                BigDecimal.valueOf(product.getPrice()),
                product.getCondition(),
                product.getCategory(),
                new ArrayList<>(product.getImageUrls()),
                product.isShippingAvailable(),
                product.getShippingWeight(),
                new HashSet<>(product.getPublishedPlatforms()),
                product.getCreatedAt()
        );
    }

    @Override
    public Product toEntity(ProductModel model) {
        if (model == null) {
            return null;
        }

        return new Product(
                model.getId(),
                model.getStatus(),
                model.getName(),
                model.getDescription(),
                model.getPrice().doubleValue(),
                model.getCondition(),
                model.getCategory(),
                model.getImageUrls(),
                model.isShippingAvailable(),
                model.getShippingWeight(),
                model.getPublishedPlatforms(),
                model.getCreatedAt()
        );
    }
}
