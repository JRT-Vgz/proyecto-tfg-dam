package com.tradespot._2_application.useCases.createProductUseCases;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IRepository;

public class CreateProductUseCase {
    private final IDtoValidator<CreateProductDTO> productDtoValidator;
    private final IRepository<Product> productRepository;

    public CreateProductUseCase(IDtoValidator<CreateProductDTO> productDtoValidator,
                                IRepository<Product> productRepository) {
        this.productDtoValidator = productDtoValidator;
        this.productRepository = productRepository;
    }

    public void execute(CreateProductDTO createProductDto) {
        boolean dtoValid = productDtoValidator.validateDTO(createProductDto);
        if (!dtoValid) {
            throw new IllegalArgumentException("No se han introducido los datos del anuncio correctamente");
        }

        Product product = new Product();
        product.setName(createProductDto.name());
        product.setDescription(createProductDto.description());
        product.setPrice(createProductDto.price());
        product.setCategory(createProductDto.category());
        product.setCondition(createProductDto.condition());
        product.setImageUrls(createProductDto.imageUrls());
        product.configureShipping(createProductDto.shippingAvailable(), createProductDto.shippingWeight());

        productRepository.add(product);
    }
}
