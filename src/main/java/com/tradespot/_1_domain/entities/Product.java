package com.tradespot._1_domain.entities;

import com.tradespot._1_domain.enums.*;

import java.time.LocalDateTime;
import java.util.*;

public class Product {

    private Long id;
    private ProductStatus status; // No setter
    private String name;
    private String description;
    private double price;
    private ProductCondition condition;
    private ProductCategory category;
    private List<String> imageUrls;
    private boolean shippingAvailable;  // No setter
    private ShippingWeight shippingWeight;  // No setter
    private Set<Marketplace> publishedPlatforms;  // No setter
    private LocalDateTime createdAt;  // No setter

    public Product() {
        this.status = ProductStatus.DRAFT;
        this.category = ProductCategory.OTHER;
        this.condition = ProductCondition.GOOD;
        this.imageUrls = new ArrayList<>();
        this.publishedPlatforms = new HashSet<>();
        this.createdAt = LocalDateTime.now();
    }

    public Product(Long id,
                   ProductStatus status,
                   String name,
                   String description,
                   double price,
                   ProductCondition condition,
                   ProductCategory category,
                   List<String> imageUrls,
                   boolean shippingAvailable,
                   ShippingWeight shippingWeight,
                   Set<Marketplace> publishedPlatforms,
                   LocalDateTime createdAt) {
        this.id = id;
        setName(name);
        setDescription(description);
        setPrice(price);
        setCategory(category != null ? category : ProductCategory.OTHER);
        setCondition(condition != null ? condition : (this.category.supportsPhysicalAttributes() ? ProductCondition.GOOD : null));
        this.imageUrls = imageUrls != null ? new ArrayList<>(imageUrls) : new ArrayList<>();
        configureShipping(shippingAvailable, shippingWeight);
        this.publishedPlatforms = publishedPlatforms != null ? new HashSet<>(publishedPlatforms) : new HashSet<>();
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.status = status != null ? status : ProductStatus.DRAFT;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (name.length() > 50) {
            throw new IllegalArgumentException("El nombre no puede superar los 50 caracteres.");
        }
        this.name = name;
    }

    public void setDescription(String description) {
        if (description != null && description.length() > 640) {
            throw new IllegalArgumentException("La descripcion no puede superar los 640 caracteres.");
        }
        this.description = description;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        if (this.status == ProductStatus.RESERVED) {
            throw new IllegalStateException("No se puede modificar el precio de un producto reservado.");
        }
        if (this.status == ProductStatus.SOLD) {
            throw new IllegalStateException("No se puede modificar el precio de un producto vendido.");
        }
        this.price = price;
    }

    public void setCategory(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula.");
        }
        this.category = category;

        if (!category.supportsPhysicalAttributes()) {
            this.condition = null;
            configureShipping(false, null);
        } else if (this.condition == null) {
            this.condition = ProductCondition.GOOD;
        }
    }

    public void setCondition(ProductCondition condition) {
        if (this.category != null && !this.category.supportsPhysicalAttributes()) {
            if (condition != null) {
                throw new IllegalStateException("La categoría " + this.category + " no admite estado físico.");
            }
            this.condition = null;
            return;
        }

        if (condition == null) {
            throw new IllegalArgumentException("Un producto de categoría física debe tener un estado de conservación.");
        }

        this.condition = condition;
    }

    public void configureShipping(boolean shippingAvailable, ShippingWeight shippingWeight) {
        if (shippingAvailable) {
            if (this.category != null && !this.category.supportsPhysicalAttributes()) {
                throw new IllegalStateException("La categoría " + this.category + " no admite envío.");
            }
            setShippingWeight(shippingWeight);
            setShippingAvailable(true);
        } else {
            setShippingAvailable(false);
        }
    }

    private void setShippingAvailable(boolean shippingAvailable) {
        if (shippingAvailable && this.shippingWeight == null) {
            throw new IllegalStateException("Asigna primero un tramo de peso antes de activar el envío.");
        }
        this.shippingAvailable = shippingAvailable;
        if (!shippingAvailable) {
            this.shippingWeight = null;
        }
    }

    private void setShippingWeight(ShippingWeight shippingWeight) {
        if (this.shippingAvailable && shippingWeight == null) {
            throw new IllegalArgumentException("No se puede quitar el peso mientras el envío esté activado.");
        }
        this.shippingWeight = shippingWeight;
    }

    public void publishTo(Marketplace marketplace) {
        if (marketplace == null) {
            throw new IllegalArgumentException("Se ha intentado publicar el producto " + name + " en un marketplace nulo.");
        }
        if (this.status == ProductStatus.RESERVED) {
            throw new IllegalStateException("No se puede publicar un producto que ya está reservado.");
        }
        if (this.status == ProductStatus.SOLD) {
            throw new IllegalStateException("No se puede publicar un producto ya vendido.");
        }
        this.publishedPlatforms.add(marketplace);
        this.status = ProductStatus.PUBLISHED;
    }

    public void publishToAll(Set<Marketplace> marketplaces) {
        if (marketplaces == null || marketplaces.isEmpty()) {
            throw new IllegalArgumentException("Debes indicar al menos un marketplace para publicar.");
        }
        for (Marketplace marketplace : marketplaces) {
            if (!this.publishedPlatforms.contains(marketplace)) {
                publishTo(marketplace);
            }
        }
    }

    public void unpublishFrom(Marketplace marketplace) {
        if (marketplace == null) {
            throw new IllegalArgumentException("Se ha intentado quitar el producto " + name + " de una marketplace nulo.");
        }
        if (this.status == ProductStatus.RESERVED) {
            throw new IllegalStateException("No se puede quitar un anuncio que esta reservado.");
        }
        this.publishedPlatforms.remove(marketplace);

        if (this.publishedPlatforms.isEmpty() && this.status == ProductStatus.PUBLISHED) {
            this.status = ProductStatus.DRAFT;
        }
    }

    public void unpublishFromAll() {
        if (this.status == ProductStatus.RESERVED) {
            throw new IllegalStateException("No se puede quitar un anuncio que esta reservado.");
        }

        this.publishedPlatforms.clear();

        if (this.status == ProductStatus.PUBLISHED) {
            this.status = ProductStatus.DRAFT;
        }
    }

    public void markAsReserved() {
        if (this.status != ProductStatus.PUBLISHED) {
            throw new IllegalStateException("Solo se puede reservar un producto que este publicado en algun marketplace.");
        }
        this.status = ProductStatus.RESERVED;
    }

    public void markAsUnreserved() {
        if (this.status == ProductStatus.RESERVED) {
            this.status = this.publishedPlatforms.isEmpty() ? ProductStatus.DRAFT : ProductStatus.PUBLISHED;
        }
    }

    public void markAsSold() {
        this.status = ProductStatus.SOLD;
        this.publishedPlatforms.clear();
    }

    public List<String> getImageUrls() {
        return Collections.unmodifiableList(this.imageUrls);
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls != null ? new ArrayList<>(imageUrls) : new ArrayList<>();
    }

    public Set<Marketplace> getPublishedPlatforms() {
        return Collections.unmodifiableSet(this.publishedPlatforms);
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("No se puede modificar el identificador de un producto que ya tiene ID asignado.");
        }
        this.id = id;
    }

    public Long getId() { return id; }

    public ProductStatus getStatus() { return status; }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public double getPrice() { return price; }

    public ProductCondition getCondition() { return condition; }

    public ProductCategory getCategory() { return category; }

    public boolean isShippingAvailable() { return shippingAvailable; }

    public ShippingWeight getShippingWeight() { return shippingWeight; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return this.id != null && Objects.equals(this.id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.id);
    }
}