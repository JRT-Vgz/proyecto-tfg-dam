package com.tradespot._3_interface_adapters.mappers.dtoMappers;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CreateProductDtoMapperTest {

    private CreateProductDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CreateProductDtoMapper();
    }

    @Test
    void shouldMapAllFieldsCorrectlyWhenShippingIsAvailable() {
        List<String> images = List.of("https://cdn.tradespot.com/img1.jpg", "https://cdn.tradespot.com/img2.jpg");
        CreateProductDTO dto = new CreateProductDTO(
                "Cámara vintage",
                "Funciona perfectamente, incluye funda original",
                120.50,
                ProductCondition.GOOD,
                ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                images,
                true,
                ShippingWeight.UP_TO_1_KG
        );

        Product result = mapper.map(dto);

        assertNotNull(result);
        assertEquals("Cámara vintage", result.getName());
        assertEquals("Funciona perfectamente, incluye funda original", result.getDescription());
        assertEquals(120.50, result.getPrice());
        assertEquals(ProductCondition.GOOD, result.getCondition());
        assertEquals(ProductCategory.TECHNOLOGY_AND_ELECTRONICS, result.getCategory());
        assertEquals(images, result.getImageUrls());
        assertTrue(result.isShippingAvailable());
        assertEquals(ShippingWeight.UP_TO_1_KG, result.getShippingWeight());
    }

    @Test
    void shouldMapProductWithShippingDisabledAndIgnoreWeight() {
        CreateProductDTO dto = new CreateProductDTO(
                "Sofá de tres plazas",
                "Solo recogida en mano",
                180.00,
                ProductCondition.FAIR,
                ProductCategory.HOME_AND_GARDEN,
                List.of("https://cdn.tradespot.com/sofa.jpg"),
                false,
                ShippingWeight.FROM_20_TO_30_KG
        );

        Product result = mapper.map(dto);

        assertNotNull(result);
        assertFalse(result.isShippingAvailable());
        assertNull(result.getShippingWeight());
    }

    @Test
    void shouldReturnNullWhenDtoIsNull() {
        Product result = mapper.map(null);

        assertNull(result);
    }
}