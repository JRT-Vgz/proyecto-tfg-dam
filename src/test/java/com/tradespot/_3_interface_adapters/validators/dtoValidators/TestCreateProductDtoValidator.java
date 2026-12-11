package com.tradespot._3_interface_adapters.validators.dtoValidators;

import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._3_interface_adapters.validators.CreateProductDtoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestCreateProductDtoValidator {

    private CreateProductDtoValidator productValidator;

    @BeforeEach
    void setUp() {
        productValidator = new CreateProductDtoValidator();
    }

    // --- CASOS VÁLIDOS ---

    @Test
    void shouldReturnTrue_WhenPhysicalProductDtoIsValid() {
        CreateProductDTO dto = new CreateProductDTO(
                "Bicicleta",
                "En buen estado, poco uso",
                120.50,
                ProductCondition.GOOD,
                ProductCategory.SPORTS_AND_LEISURE,
                List.of("bici1.jpg", "bici2.jpg"),
                true,
                ShippingWeight.FROM_10_TO_20_KG
        );

        assertTrue(productValidator.validateDTO(dto));
    }

    @Test
    void shouldReturnTrue_WhenNonPhysicalProductDtoIsValid() {
        CreateProductDTO dto = new CreateProductDTO(
                "Piso en alquiler",
                null,
                850.0,
                null,
                ProductCategory.REAL_ESTATE,
                null,
                false,
                null
        );

        assertTrue(productValidator.validateDTO(dto));
    }

    // --- DTO NULO Y NOMBRE ---

    @Test
    void shouldReturnFalse_WhenDtoIsNull() {
        assertFalse(productValidator.validateDTO(null));
    }

    @Test
    void shouldReturnFalse_WhenNameIsEmptyBlankOrExceedsMaxLength() {
        CreateProductDTO dtoEmpty = new CreateProductDTO("", "Descripción válida", 50.0,
                ProductCondition.GOOD, ProductCategory.OTHER, null, false, null);
        CreateProductDTO dtoBlank = new CreateProductDTO("   ", "Descripción válida", 50.0,
                ProductCondition.GOOD, ProductCategory.OTHER, null, false, null);
        CreateProductDTO dtoNull = new CreateProductDTO(null, "Descripción válida", 50.0,
                ProductCondition.GOOD, ProductCategory.OTHER, null, false, null);
        CreateProductDTO dtoTooLong = new CreateProductDTO("a".repeat(51), "Descripción válida", 50.0,
                ProductCondition.GOOD, ProductCategory.OTHER, null, false, null);

        assertFalse(productValidator.validateDTO(dtoEmpty));
        assertFalse(productValidator.validateDTO(dtoBlank));
        assertFalse(productValidator.validateDTO(dtoNull));
        assertFalse(productValidator.validateDTO(dtoTooLong));
    }

    // --- DESCRIPCIÓN Y PRECIO ---

    @Test
    void shouldReturnFalse_WhenDescriptionExceedsMaxLength() {
        String longDescription = "a".repeat(641);
        CreateProductDTO dto = new CreateProductDTO("Móvil", longDescription, 200.0,
                ProductCondition.LIKE_NEW, ProductCategory.TECHNOLOGY_AND_ELECTRONICS, null, false, null);

        assertFalse(productValidator.validateDTO(dto));
    }

    @Test
    void shouldReturnFalse_WhenPriceIsNaNInfiniteOrNegative() {
        CreateProductDTO dtoNaN = new CreateProductDTO("Teclado", "Mecánico", Double.NaN,
                ProductCondition.GOOD, ProductCategory.TECHNOLOGY_AND_ELECTRONICS, null, false, null);
        CreateProductDTO dtoInfinite = new CreateProductDTO("Ratón", "Inalámbrico", Double.POSITIVE_INFINITY,
                ProductCondition.GOOD, ProductCategory.TECHNOLOGY_AND_ELECTRONICS, null, false, null);
        CreateProductDTO dtoNegative = new CreateProductDTO("Monitor", "24 pulgadas", -10.0,
                ProductCondition.GOOD, ProductCategory.TECHNOLOGY_AND_ELECTRONICS, null, false, null);

        assertFalse(productValidator.validateDTO(dtoNaN));
        assertFalse(productValidator.validateDTO(dtoInfinite));
        assertFalse(productValidator.validateDTO(dtoNegative));
    }

    // --- CATEGORÍA Y CONDICIÓN ---

    @Test
    void shouldReturnFalse_WhenCategoryIsNullOrPhysicalProductLacksCondition() {
        CreateProductDTO dtoNullCategory = new CreateProductDTO("Silla", "Madera", 30.0,
                ProductCondition.GOOD, null, null, false, null);
        CreateProductDTO dtoPhysicalWithoutCondition = new CreateProductDTO("Silla", "Madera", 30.0,
                null, ProductCategory.HOME_AND_GARDEN, null, false, null);

        assertFalse(productValidator.validateDTO(dtoNullCategory));
        assertFalse(productValidator.validateDTO(dtoPhysicalWithoutCondition));
    }

    @Test
    void shouldReturnFalse_WhenNonPhysicalCategoryHasConditionOrShipping() {
        CreateProductDTO jobWithCondition = new CreateProductDTO("Camarero", "Turno tarde", 1200.0,
                ProductCondition.NEW, ProductCategory.JOBS, null, false, null);
        CreateProductDTO serviceWithShipping = new CreateProductDTO("Clases particulares", "Matemáticas", 15.0,
                null, ProductCategory.SERVICES, null, true, ShippingWeight.UP_TO_1_KG);

        assertFalse(productValidator.validateDTO(jobWithCondition));
        assertFalse(productValidator.validateDTO(serviceWithShipping));
    }

    // --- ENVÍO, PESO E IMÁGENES ---

    @Test
    void shouldReturnFalse_WhenShippingAndWeightAreInconsistent() {
        CreateProductDTO shippingWithoutWeight = new CreateProductDTO("Libro", "Tapa dura", 12.0,
                ProductCondition.GOOD, ProductCategory.MOVIES_BOOKS_AND_MUSIC, null, true, null);
        CreateProductDTO weightWithoutShipping = new CreateProductDTO("Libro", "Tapa dura", 12.0,
                ProductCondition.GOOD, ProductCategory.MOVIES_BOOKS_AND_MUSIC, null, false, ShippingWeight.UP_TO_1_KG);

        assertFalse(productValidator.validateDTO(shippingWithoutWeight));
        assertFalse(productValidator.validateDTO(weightWithoutShipping));
    }

    @Test
    void shouldReturnFalse_WhenImageUrlsContainNullOrBlankEntries() {
        CreateProductDTO dtoBlankUrl = new CreateProductDTO("Cámara", "Réflex", 250.0,
                ProductCondition.LIKE_NEW, ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                List.of("foto1.jpg", "   "), false, null);
        CreateProductDTO dtoNullUrl = new CreateProductDTO("Cámara", "Réflex", 250.0,
                ProductCondition.LIKE_NEW, ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                Arrays.asList("foto1.jpg", null), false, null);

        assertFalse(productValidator.validateDTO(dtoBlankUrl));
        assertFalse(productValidator.validateDTO(dtoNullUrl));
    }
}