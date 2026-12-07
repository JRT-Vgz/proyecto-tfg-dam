package com.tradespot._2_application.useCases.createProductUseCases;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        CreateProductDTO dto = new CreateProductDTO("Bicicleta", "Como nueva", 150.0);
        when(productDtoValidator.validateProductDTO(dto)).thenReturn(true);

        useCase.execute(dto);

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(1)).add(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();
        assertEquals("Bicicleta", savedProduct.getName());
        assertEquals("Como nueva", savedProduct.getDescription());
        assertEquals(150.0, savedProduct.getPrice());
    }

    @Test
    void shouldThrowExceptionAndNotSave_WhenDtoIsInvalid() {
        CreateProductDTO dto = new CreateProductDTO("", "Sin nombre", 50.0);
        when(productDtoValidator.validateProductDTO(dto)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(dto));

        verify(productRepository, never()).add(any());
    }
}