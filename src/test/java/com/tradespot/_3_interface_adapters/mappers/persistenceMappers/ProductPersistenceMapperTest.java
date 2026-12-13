package com.tradespot._3_interface_adapters.mappers.persistenceMappers;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.*;
import com.tradespot._3_interface_adapters.persistence.models.ProductModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProductPersistenceMapperTest {

    private ProductPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ProductPersistenceMapper();
    }

    @Test
    void shouldMapEntityProductToPersistenceModel() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 12, 18, 30);
        List<String> images = List.of("https://cdn.tradespot.com/1.jpg", "https://cdn.tradespot.com/2.jpg");
        Set<Marketplace> platforms = Set.of(Marketplace.WALLAPOP, Marketplace.EBAY);

        Product product = new Product(
                10L,
                ProductStatus.PUBLISHED,
                "Teclado mecánico",
                "Switches marrón, retroiluminado",
                75.95,
                ProductCondition.LIKE_NEW,
                ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                images,
                true,
                ShippingWeight.UP_TO_1_KG,
                platforms,
                createdAt
        );

        ProductModel model = mapper.toModel(product);

        assertNotNull(model);
        assertEquals(10L, model.getId());
        assertEquals(ProductStatus.PUBLISHED, model.getStatus());
        assertEquals("Teclado mecánico", model.getName());
        assertEquals("Switches marrón, retroiluminado", model.getDescription());
        assertEquals(BigDecimal.valueOf(75.95), model.getPrice());
        assertEquals(ProductCondition.LIKE_NEW, model.getCondition());
        assertEquals(ProductCategory.TECHNOLOGY_AND_ELECTRONICS, model.getCategory());
        assertEquals(images, model.getImageUrls());
        assertTrue(model.isShippingAvailable());
        assertEquals(ShippingWeight.UP_TO_1_KG, model.getShippingWeight());
        assertEquals(platforms, model.getPublishedPlatforms());
        assertEquals(createdAt, model.getCreatedAt());
    }

    @Test
    void shouldMapPersistenceModelToEntityProduct() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 12, 19, 0);
        List<String> images = List.of("https://cdn.tradespot.com/guitarra.jpg");
        Set<Marketplace> platforms = Set.of(Marketplace.EBAY);

        ProductModel model = new ProductModel(
                25L,
                ProductStatus.SOLD,
                "Guitarra acústica",
                "Incluye funda acolchada",
                BigDecimal.valueOf(150.00),
                ProductCondition.GOOD,
                ProductCategory.SPORTS_AND_LEISURE,
                images,
                false,
                null,
                platforms,
                createdAt
        );

        Product product = mapper.toEntity(model);

        assertNotNull(product);
        assertEquals(25L, product.getId());
        assertEquals(ProductStatus.SOLD, product.getStatus());
        assertEquals("Guitarra acústica", product.getName());
        assertEquals("Incluye funda acolchada", product.getDescription());
        assertEquals(150.0, product.getPrice());
        assertEquals(ProductCondition.GOOD, product.getCondition());
        assertEquals(ProductCategory.SPORTS_AND_LEISURE, product.getCategory());
        assertEquals(images, product.getImageUrls());
        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());
        assertEquals(platforms, product.getPublishedPlatforms());
        assertEquals(createdAt, product.getCreatedAt());
    }

    @Test
    void shouldReturnNullWhenInputsAreNull() {
        assertNull(mapper.toModel(null));
        assertNull(mapper.toEntity(null));
    }

    @Test
    void shouldReconstructSoldAndReservedProductsWithoutTriggeringPriceLock() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 13, 10, 0);

        ProductModel soldModel = new ProductModel(
                30L,
                ProductStatus.SOLD,
                "Cámara réflex",
                "Con objetivo 50mm",
                BigDecimal.valueOf(320.00),
                ProductCondition.LIKE_NEW,
                ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                List.of(),
                false,
                null,
                Set.of(),
                createdAt
        );

        ProductModel reservedModel = new ProductModel(
                31L,
                ProductStatus.RESERVED,
                "Bicicleta de carretera",
                "Talla M",
                BigDecimal.valueOf(450.00),
                ProductCondition.GOOD,
                ProductCategory.SPORTS_AND_LEISURE,
                List.of(),
                true,
                ShippingWeight.FROM_10_TO_20_KG,
                Set.of(Marketplace.WALLAPOP),
                createdAt
        );

        Product soldProduct = assertDoesNotThrow(() -> mapper.toEntity(soldModel));
        Product reservedProduct = assertDoesNotThrow(() -> mapper.toEntity(reservedModel));

        assertEquals(ProductStatus.SOLD, soldProduct.getStatus());
        assertEquals(320.00, soldProduct.getPrice());

        assertEquals(ProductStatus.RESERVED, reservedProduct.getStatus());
        assertEquals(450.00, reservedProduct.getPrice());
        assertTrue(reservedProduct.isShippingAvailable());
        assertEquals(ShippingWeight.FROM_10_TO_20_KG, reservedProduct.getShippingWeight());
    }
}