package com.tradespot._2_application.useCases.createProductUseCases;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IMapper;
import com.tradespot._2_application.interfaces.IRepository;

public class CreateProductUseCase {
    private final IDtoValidator<CreateProductDTO> productDtoValidator;
    private final IMapper<CreateProductDTO, Product> productMapper;
    private final IRepository<Product> productRepository;

    public CreateProductUseCase(IDtoValidator<CreateProductDTO> productDtoValidator,
                                IMapper<CreateProductDTO, Product> productMapper,
                                IRepository<Product> productRepository) {
        this.productDtoValidator = productDtoValidator;
        this.productMapper = productMapper;
        this.productRepository = productRepository;
    }

    public void execute(CreateProductDTO createProductDto) {
        boolean dtoValid = productDtoValidator.validateDTO(createProductDto);
        if (!dtoValid) {
            throw new IllegalArgumentException("No se han introducido los datos del anuncio correctamente");
        }

        Product product = productMapper.map(createProductDto);

        productRepository.add(product);
    }
}
