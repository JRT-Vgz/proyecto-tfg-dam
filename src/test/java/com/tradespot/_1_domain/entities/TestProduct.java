package com.tradespot._1_domain.entities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestProduct {

    @Test
    void shouldCreateProduct_WhenDataIsValid() {
        Product product = new Product(1, "Cámara", "Réflex digital", 250.0);
        assertEquals(1, product.getId());
        assertEquals("Cámara", product.getName());
        assertEquals("Réflex digital", product.getDescription());
        assertEquals(250.0, product.getPrice());
    }

    @Test
    void shouldThrowException_WhenConstructorReceivesNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Product(1, "Cámara", "Réflex digital", -10.0);
        });
    }

    @Test
    void shouldThrowException_WhenSetPriceReceivesNegativePrice() {
        Product product = new Product();
        assertThrows(IllegalArgumentException.class, () -> { product.setPrice(-0.01);
        });
    }

    @Test
    void shouldThrowException_WhenConstructorReceivesInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1, null, "Desc", 50.0));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "", "Desc", 50.0));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "   ", "Desc", 50.0));
    }

    @Test
    void shouldThrowException_WhenSetNameReceivesInvalidName() {
        Product product = new Product();
        assertThrows(IllegalArgumentException.class, () -> product.setName(null));
        assertThrows(IllegalArgumentException.class, () -> product.setName(""));
        assertThrows(IllegalArgumentException.class, () -> product.setName("   "));
    }
}