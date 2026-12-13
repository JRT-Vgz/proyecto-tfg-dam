package com.tradespot._3_interface_adapters.mappers.dtoMappers;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IMapper;

public class CreateProductDtoMapper implements IMapper<CreateProductDTO, Product> {

    @Override
    public Product map(CreateProductDTO dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setCategory(dto.category());
        product.setCondition(dto.condition());
        product.setImageUrls(dto.imageUrls());
        product.configureShipping(dto.shippingAvailable(), dto.shippingWeight());

        return product;
    }
}
