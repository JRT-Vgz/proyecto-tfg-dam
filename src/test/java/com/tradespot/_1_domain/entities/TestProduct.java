package com.tradespot._1_domain.entities;

import com.tradespot._1_domain.enums.Marketplace;
import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ProductStatus;
import com.tradespot._1_domain.enums.ShippingWeight;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TestProduct {

    // --- CONSTRUCTORES Y VALORES POR DEFECTO ---

    @Test
    void shouldCreateDefaultProduct_WithValidInitialValues() {
        Product product = new Product();

        assertNull(product.getId());
        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertEquals(ProductCategory.OTHER, product.getCategory());
        assertEquals(ProductCondition.GOOD, product.getCondition());
        assertNotNull(product.getImageUrls());
        assertTrue(product.getImageUrls().isEmpty());
        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());
        assertNotNull(product.getPublishedPlatforms());
        assertTrue(product.getPublishedPlatforms().isEmpty());
        assertNotNull(product.getCreatedAt());
    }

    @Test
    void shouldCreateProduct_WhenAllDataIsValid() {
        LocalDateTime now = LocalDateTime.now();
        List<String> images = List.of("img1.jpg", "img2.jpg");
        Set<Marketplace> platforms = Set.of(Marketplace.WALLAPOP);

        Product product = new Product(
                1L,
                ProductStatus.PUBLISHED,
                "Cámara",
                "Réflex digital en perfecto estado",
                250.0,
                ProductCondition.LIKE_NEW,
                ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                images,
                true,
                ShippingWeight.FROM_1_TO_2_KG,
                platforms,
                now
        );

        assertEquals(1L, product.getId());
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
        assertEquals("Cámara", product.getName());
        assertEquals("Réflex digital en perfecto estado", product.getDescription());
        assertEquals(250.0, product.getPrice());
        assertEquals(ProductCondition.LIKE_NEW, product.getCondition());
        assertEquals(ProductCategory.TECHNOLOGY_AND_ELECTRONICS, product.getCategory());
        assertEquals(images, product.getImageUrls());
        assertTrue(product.isShippingAvailable());
        assertEquals(ShippingWeight.FROM_1_TO_2_KG, product.getShippingWeight());
        assertEquals(platforms, product.getPublishedPlatforms());
        assertEquals(now, product.getCreatedAt());
    }

    @Test
    void shouldApplyDefaultValues_WhenFullConstructorReceivesNullOptionalFields() {
        Product product = new Product(
                1L,
                null,
                "Cámara",
                null,
                100.0,
                null,
                null,
                null,
                false,
                null,
                null,
                null
        );

        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertNull(product.getDescription());
        assertEquals(ProductCondition.GOOD, product.getCondition());
        assertEquals(ProductCategory.OTHER, product.getCategory());
        assertNotNull(product.getImageUrls());
        assertTrue(product.getImageUrls().isEmpty());
        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());
        assertNotNull(product.getPublishedPlatforms());
        assertTrue(product.getPublishedPlatforms().isEmpty());
        assertNotNull(product.getCreatedAt());
    }

    @Test
    void shouldReconstructSoldAndReservedProducts_WithoutTriggeringPriceLock() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 13, 10, 0);

        Product soldProduct = assertDoesNotThrow(() -> new Product(
                10L,
                ProductStatus.SOLD,
                "Cámara réflex",
                "Con objetivo 50mm",
                320.00,
                ProductCondition.LIKE_NEW,
                ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                List.of(),
                false,
                null,
                Set.of(),
                createdAt
        ));

        Product reservedProduct = assertDoesNotThrow(() -> new Product(
                11L,
                ProductStatus.RESERVED,
                "Bicicleta de carretera",
                "Talla M",
                450.00,
                ProductCondition.GOOD,
                ProductCategory.SPORTS_AND_LEISURE,
                List.of(),
                true,
                ShippingWeight.FROM_10_TO_20_KG,
                Set.of(Marketplace.WALLAPOP),
                createdAt
        ));

        assertEquals(ProductStatus.SOLD, soldProduct.getStatus());
        assertEquals(320.00, soldProduct.getPrice());
        assertEquals(ProductStatus.RESERVED, reservedProduct.getStatus());
        assertEquals(450.00, reservedProduct.getPrice());
    }

    // --- VALIDACIONES DE NOMBRE ---

    @Test
    void shouldThrowException_WhenConstructorReceivesInvalidName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1L, ProductStatus.DRAFT, null, "Desc", 50.0, null, null,
                        null, false, null, null, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1L, ProductStatus.DRAFT, "", "Desc", 50.0, null, null,
                        null, false, null, null, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1L, ProductStatus.DRAFT, "   ", "Desc", 50.0, null, null,
                        null, false, null, null, null));
    }

    @Test
    void shouldThrowException_WhenSetNameReceivesInvalidName() {
        Product product = new Product();
        assertThrows(IllegalArgumentException.class, () -> product.setName(null));
        assertThrows(IllegalArgumentException.class, () -> product.setName(""));
        assertThrows(IllegalArgumentException.class, () -> product.setName("   "));
    }

    @Test
    void shouldThrowException_WhenNameExceedsMaxLength() {
        Product product = new Product();
        String longName = "a".repeat(51);

        assertThrows(IllegalArgumentException.class, () -> product.setName(longName));
        assertDoesNotThrow(() -> product.setName("a".repeat(50)));
    }

    // --- VALIDACIONES DE DESCRIPCIÓN ---

    @Test
    void shouldAllowNullOrValidDescription_AndThrowWhenExceedsMaxLength() {
        Product product = new Product();

        assertDoesNotThrow(() -> product.setDescription(null));
        assertDoesNotThrow(() -> product.setDescription("a".repeat(640)));

        String longDescription = "a".repeat(641);
        assertThrows(IllegalArgumentException.class, () -> product.setDescription(longDescription));
    }

    // --- VALIDACIONES DE PRECIO ---

    @Test
    void shouldThrowException_WhenConstructorReceivesNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(1L, ProductStatus.DRAFT, "Cámara", "Réflex digital", -10.0, null,
                        null, null, false, null, null, null));
    }

    @Test
    void shouldThrowException_WhenSetPriceReceivesNegativePrice() {
        Product product = new Product();
        assertThrows(IllegalArgumentException.class, () -> product.setPrice(-0.01));
    }

    @Test
    void shouldThrowException_WhenModifyingPriceOfReservedOrSoldProduct() {
        Product product = new Product();
        product.setName("Cámara");
        product.setPrice(100.0);
        product.publishTo(Marketplace.WALLAPOP);

        product.markAsReserved();
        assertThrows(IllegalStateException.class, () -> product.setPrice(90.0));

        product.markAsSold();
        assertThrows(IllegalStateException.class, () -> product.setPrice(80.0));
    }

    // --- CATEGORÍAS NO FÍSICAS Y ATRIBUTOS FÍSICOS ---

    @Test
    void shouldCreateNonPhysicalCategoryProduct_WithNullConditionAndNoShipping() {
        Product product = new Product(
                1L,
                ProductStatus.DRAFT,
                "Piso en el centro",
                "3 habitaciones",
                120000.0,
                null,
                ProductCategory.REAL_ESTATE,
                null,
                false,
                ShippingWeight.FROM_1_TO_2_KG,
                null,
                null
        );

        assertEquals(ProductCategory.REAL_ESTATE, product.getCategory());
        assertNull(product.getCondition());
        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());
    }

    @Test
    void shouldThrowException_WhenNonPhysicalCategoryReceivesConditionOrShipping() {
        Product jobOffer = new Product();
        jobOffer.setCategory(ProductCategory.JOBS);

        assertThrows(IllegalStateException.class, () -> jobOffer.setCondition(ProductCondition.NEW));
        assertThrows(IllegalStateException.class, () -> jobOffer.configureShipping(true, ShippingWeight.UP_TO_1_KG));
        assertThrows(IllegalStateException.class, () ->
                new Product(1L, ProductStatus.DRAFT, "Fontanero", "Servicios", 30.0,
                        ProductCondition.GOOD, ProductCategory.SERVICES, null, false, null, null, null));
    }

    @Test
    void shouldThrowException_WhenPhysicalCategoryReceivesNullCondition() {
        Product product = new Product();
        product.setCategory(ProductCategory.TECHNOLOGY_AND_ELECTRONICS);

        assertThrows(IllegalArgumentException.class, () -> product.setCondition(null));
    }

    @Test
    void shouldClearAndRestorePhysicalAttributes_WhenSwitchingCategories() {
        Product product = new Product();
        product.setCategory(ProductCategory.TECHNOLOGY_AND_ELECTRONICS);
        product.setCondition(ProductCondition.LIKE_NEW);
        product.configureShipping(true, ShippingWeight.UP_TO_1_KG);

        // Cambiar a categoría no física limpia condición y envío
        product.setCategory(ProductCategory.SERVICES);
        assertNull(product.getCondition());
        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());

        // Volver a categoría física restaura condición por defecto
        product.setCategory(ProductCategory.OTHER);
        assertEquals(ProductCondition.GOOD, product.getCondition());
    }

    // --- CONFIGURACIÓN DE ENVÍO Y PESO ---

    @Test
    void shouldConfigureShipping_WhenValidWeightIsProvided() {
        Product product = new Product();

        product.configureShipping(true, ShippingWeight.UP_TO_1_KG);
        assertTrue(product.isShippingAvailable());
        assertEquals(ShippingWeight.UP_TO_1_KG, product.getShippingWeight());

        product.configureShipping(true, ShippingWeight.FROM_5_TO_10_KG);
        assertTrue(product.isShippingAvailable());
        assertEquals(ShippingWeight.FROM_5_TO_10_KG, product.getShippingWeight());
    }

    @Test
    void shouldResetShippingWeightToNull_WhenShippingIsDisabled() {
        Product product = new Product();
        product.configureShipping(true, ShippingWeight.FROM_2_TO_5_KG);

        product.configureShipping(false, ShippingWeight.FROM_2_TO_5_KG);

        assertFalse(product.isShippingAvailable());
        assertNull(product.getShippingWeight());
    }

    @Test
    void shouldThrowException_WhenShippingIsEnabledWithoutWeight() {
        Product product = new Product();

        assertThrows(IllegalStateException.class, () -> product.configureShipping(true, null));
        assertThrows(IllegalStateException.class, () ->
                new Product(1L, ProductStatus.DRAFT, "Cámara", "Desc", 50.0, null,
                        null, null, true, null, null, null));
    }

    // --- PUBLICACIÓN Y RETIRADA DE MARKETPLACES ---

    @Test
    void shouldPublishToMarketplaces_AndTransitionDraftToPublished() {
        Product product = new Product();
        product.setName("Cámara");

        product.publishTo(Marketplace.WALLAPOP);
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
        assertEquals(Set.of(Marketplace.WALLAPOP), product.getPublishedPlatforms());

        product.publishTo(Marketplace.EBAY);
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
        assertEquals(Set.of(Marketplace.WALLAPOP, Marketplace.EBAY), product.getPublishedPlatforms());
    }

    @Test
    void shouldThrowException_WhenPublishingToNullOrWhenReservedOrSold() {
        Product product = new Product();
        product.setName("Cámara");

        assertThrows(IllegalArgumentException.class, () -> product.publishTo(null));

        product.publishTo(Marketplace.WALLAPOP);
        product.markAsReserved();
        assertThrows(IllegalStateException.class, () -> product.publishTo(Marketplace.EBAY));

        product.markAsSold();
        assertThrows(IllegalStateException.class, () -> product.publishTo(Marketplace.EBAY));
    }

    @Test
    void shouldUnpublishFromMarketplace_AndRevertToDraftOnlyWhenNoPlatformsRemain() {
        Product product = new Product();
        product.setName("Cámara");
        product.publishTo(Marketplace.WALLAPOP);
        product.publishTo(Marketplace.VINTED);

        product.unpublishFrom(Marketplace.WALLAPOP);
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
        assertEquals(Set.of(Marketplace.VINTED), product.getPublishedPlatforms());

        product.unpublishFrom(Marketplace.VINTED);
        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertTrue(product.getPublishedPlatforms().isEmpty());
    }

    @Test
    void shouldUnpublishFromAll_AndRevertToDraft() {
        Product product = new Product();
        product.setName("Cámara");
        product.publishTo(Marketplace.WALLAPOP);
        product.publishTo(Marketplace.EBAY);

        product.unpublishFromAll();

        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertTrue(product.getPublishedPlatforms().isEmpty());
    }

    @Test
    void shouldThrowException_WhenUnpublishingNullOrReservedProduct() {
        Product product = new Product();
        product.setName("Cámara");
        product.publishTo(Marketplace.WALLAPOP);

        assertThrows(IllegalArgumentException.class, () -> product.unpublishFrom(null));

        product.markAsReserved();
        assertThrows(IllegalStateException.class, () -> product.unpublishFrom(Marketplace.WALLAPOP));
        assertThrows(IllegalStateException.class, product::unpublishFromAll);
    }

    // --- RESERVA Y VENTA ---

    @Test
    void shouldReserveAndUnreserveProductCorrectly() {
        Product product = new Product();
        product.setName("Cámara");

        // No se puede reservar en estado DRAFT
        assertThrows(IllegalStateException.class, product::markAsReserved);

        product.publishTo(Marketplace.WALLAPOP);
        product.markAsReserved();
        assertEquals(ProductStatus.RESERVED, product.getStatus());

        product.markAsUnreserved();
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
    }

    @Test
    void shouldMarkAsSold_AndClearPublishedPlatforms() {
        Product product = new Product();
        product.setName("Cámara");
        product.publishTo(Marketplace.WALLAPOP);
        product.publishTo(Marketplace.EBAY);

        product.markAsSold();

        assertEquals(ProductStatus.SOLD, product.getStatus());
        assertTrue(product.getPublishedPlatforms().isEmpty());
    }

    // --- ENCAPSULACIÓN Y COLECCIONES INMUTABLES ---

    @Test
    void shouldReturnUnmodifiableCollections_AndHandleNullImageList() {
        Product product = new Product();
        product.setImageUrls(null);
        assertNotNull(product.getImageUrls());
        assertTrue(product.getImageUrls().isEmpty());

        product.setImageUrls(List.of("foto1.png"));
        product.setName("Cámara");
        product.publishTo(Marketplace.WALLAPOP);

        assertThrows(UnsupportedOperationException.class, () -> product.getImageUrls().add("foto2.png"));
        assertThrows(UnsupportedOperationException.class, () -> product.getPublishedPlatforms().clear());
    }

    // --- IDENTIDAD DE ENTIDAD (ID, EQUALS Y HASHCODE) ---

    @Test
    void shouldAllowSettingIdOnlyOnce_WhenIdIsNull() {
        Product product = new Product();
        assertNull(product.getId());

        product.setId(42L);
        assertEquals(42L, product.getId());

        assertThrows(IllegalStateException.class, () -> product.setId(99L));
    }

    @Test
    void shouldEvaluateEqualityBasedOnlyOnNonNullId() {
        Product unsavedA = new Product();
        unsavedA.setName("Producto A");
        Product unsavedB = new Product();
        unsavedB.setName("Producto A");

        // Dos productos sin ID (null) nunca son iguales
        assertNotEquals(unsavedA, unsavedB);

        // Dos instancias con el mismo ID son iguales aunque cambien otros atributos
        unsavedA.setId(1L);
        unsavedB.setId(1L);
        unsavedB.setName("Producto modificado");
        unsavedB.setPrice(999.0);

        assertEquals(unsavedA, unsavedB);
        assertEquals(unsavedA.hashCode(), unsavedB.hashCode());

        // Distinto ID implica distinta entidad
        Product differentId = new Product();
        differentId.setId(2L);
        assertNotEquals(unsavedA, differentId);
    }
}