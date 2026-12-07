package com.tradespot._3_interface_adapters.validators.dtoValidators;

import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._3_interface_adapters.validators.CreateProductDtoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TestCreateProductDtoValidator {

    private CreateProductDtoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CreateProductDtoValidator();
    }

    @Test
    void shouldReturnTrue_WhenDtoIsValid() {
        CreateProductDTO dto = new CreateProductDTO("Bicicleta", "En buen estado, poco uso", 120.50);

        assertTrue(validator.validateProductDTO(dto));
    }

    @Test
    void shouldReturnFalse_WhenDtoIsNull() {
        assertFalse(validator.validateProductDTO(null));
    }

    @Test
    void shouldReturnFalse_WhenNameIsEmptyOrBlank() {
        CreateProductDTO dtoEmpty = new CreateProductDTO("", "Descripción válida", 50.0);
        CreateProductDTO dtoBlank = new CreateProductDTO("   ", "Descripción válida", 50.0);
        CreateProductDTO dtoNull = new CreateProductDTO(null, "Descripción válida", 50.0);

        assertFalse(validator.validateProductDTO(dtoEmpty));
        assertFalse(validator.validateProductDTO(dtoBlank));
        assertFalse(validator.validateProductDTO(dtoNull));
    }

    @Test
    void shouldReturnFalse_WhenDescriptionExceedsMaxLength() {
        // Creamos un texto de 641 caracteres
        String longDescription = "a".repeat(641);
        CreateProductDTO dto = new CreateProductDTO("Móvil", longDescription, 200.0);

        assertFalse(validator.validateProductDTO(dto));
    }

    @Test
    void shouldReturnFalse_WhenPriceIsNaNOrInfinite() {
        CreateProductDTO dtoNaN = new CreateProductDTO("Teclado", "Mecánico", Double.NaN);
        CreateProductDTO dtoInfinite = new CreateProductDTO("Ratón", "Inalámbrico", Double.POSITIVE_INFINITY);

        assertFalse(validator.validateProductDTO(dtoNaN));
        assertFalse(validator.validateProductDTO(dtoInfinite));
    }
}