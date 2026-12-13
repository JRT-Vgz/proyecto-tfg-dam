package com.tradespot._2_application.useCases.createProductUseCases;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IMapper;
import com.tradespot._2_application.interfaces.IRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestCreateProductUseCase {

    @Mock
    private IDtoValidator<CreateProductDTO> productDtoValidator;

    @Mock
    private IRepository<Product> productRepository;

    @Mock
    private IMapper<CreateProductDTO, Product> productMapper;

    @InjectMocks
    private CreateProductUseCase useCase;

    @Test
    void shouldSaveProduct_WhenDtoIsValid() {
        CreateProductDTO dto = new CreateProductDTO(
                "Bicicleta",
                "Como nueva",
                150.0,
                ProductCondition.LIKE_NEW,
                ProductCategory.SPORTS_AND_LEISURE,
                List.of("bici1.jpg", "bici2.jpg"),
                true,
                ShippingWeight.FROM_10_TO_20_KG
        );

        Product mappedProduct = new Product();
        mappedProduct.setName("Bicicleta");
        mappedProduct.setDescription("Como nueva");
        mappedProduct.setPrice(150.0);
        mappedProduct.setCategory(ProductCategory.SPORTS_AND_LEISURE);
        mappedProduct.setCondition(ProductCondition.LIKE_NEW);
        mappedProduct.setImageUrls(List.of("bici1.jpg", "bici2.jpg"));
        mappedProduct.configureShipping(true, ShippingWeight.FROM_10_TO_20_KG);

        when(productDtoValidator.validateDTO(dto)).thenReturn(true);
        when(productMapper.map(dto)).thenReturn(mappedProduct);

        useCase.execute(dto);

        verify(productDtoValidator, times(1)).validateDTO(dto);
        verify(productMapper, times(1)).map(dto);
        verify(productRepository, times(1)).add(mappedProduct);
    }

    @Test
    void shouldThrowExceptionAndNotSave_WhenDtoIsInvalid() {
        CreateProductDTO dto = new CreateProductDTO(
                "",
                "Sin nombre",
                50.0,
                ProductCondition.GOOD,
                ProductCategory.OTHER,
                List.of(),
                false,
                null
        );
        when(productDtoValidator.validateDTO(dto)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(dto));

        verify(productMapper, never()).map(any());
        verify(productRepository, never()).add(any());
    }
}