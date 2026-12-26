package com.tradespot._2_application.useCases.marketplace;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.Marketplace;
import com.tradespot._1_domain.enums.ProductStatus;
import com.tradespot._2_application.DTOs.PublishProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IMarketplaceGateway;
import com.tradespot._2_application.interfaces.IRepository;
import com.tradespot._3_interface_adapters.validators.IValidator;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class PublishProductUseCase {

    private final IRepository<Product> productRepository;
    private final IMarketplaceGateway marketplaceGateway;
    private final IDtoValidator<PublishProductDTO> publishProductDtoValidator;

    public PublishProductUseCase(IRepository<Product> productRepository,
                                 IMarketplaceGateway marketplaceGateway,
                                 IDtoValidator<PublishProductDTO> publishProductDtoValidator) {
        this.productRepository = productRepository;
        this.marketplaceGateway = marketplaceGateway;
        this.publishProductDtoValidator = publishProductDtoValidator;
    }

    public void execute(PublishProductDTO dto) {
        publishProductDtoValidator.validateDTO(dto);

        // POR AQUI
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + dto.getProductId()));

        if (product.getStatus() == ProductStatus.RESERVED || product.getStatus() == ProductStatus.SOLD) {
            throw new IllegalStateException("No se puede publicar un producto en estado " + product.getStatus() + ".");
        }

        Set<Marketplace> pendingMarketplaces = dto.getTargetMarketplaces().stream()
                .filter(marketplace -> !product.getPublishedPlatforms().contains(marketplace))
                .collect(Collectors.toSet());

        if (pendingMarketplaces.isEmpty()) {
            return;
        }

        marketplaceGateway.publish(product, pendingMarketplaces);
        product.publishToAll(pendingMarketplaces);
        productRepository.update(product);
    }
}
