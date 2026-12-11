package com.tradespot._2_application.useCases.createProductUseCases;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestCreateProductUseCase {

    @Mock
    private IDtoValidator<CreateProductDTO> productDtoValidator;

    @Mock
    private IRepository<Product> productRepository;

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
        when(productDtoValidator.validateDTO(dto)).thenReturn(true);

        useCase.execute(dto);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(1)).add(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();
        assertEquals("Bicicleta", savedProduct.getName());
        assertEquals("Como nueva", savedProduct.getDescription());
        assertEquals(150.0, savedProduct.getPrice());
        assertEquals(ProductCondition.LIKE_NEW, savedProduct.getCondition());
        assertEquals(ProductCategory.SPORTS_AND_LEISURE, savedProduct.getCategory());
        assertEquals(List.of("bici1.jpg", "bici2.jpg"), savedProduct.getImageUrls());
        assertTrue(savedProduct.isShippingAvailable());
        assertEquals(ShippingWeight.FROM_10_TO_20_KG, savedProduct.getShippingWeight());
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

        verify(productRepository, never()).add(any());
    }
}