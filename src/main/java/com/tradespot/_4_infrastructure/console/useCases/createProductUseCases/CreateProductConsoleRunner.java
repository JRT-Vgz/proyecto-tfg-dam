package com.tradespot._4_infrastructure.console.usecases.createproduct;

import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.useCases.createProductUseCases.CreateProductUseCase;
import com.tradespot._3_interface_adapters.mappers.dtoMappers.CreateProductDtoMapper;
import com.tradespot._3_interface_adapters.mappers.persistenceMappers.ProductPersistenceMapper;
import com.tradespot._3_interface_adapters.persistence.hibernate.HibernateUtil;
import com.tradespot._3_interface_adapters.repositories.ProductRepository;
import com.tradespot._3_interface_adapters.validators.dtoValidators.CreateProductDtoValidator;

import java.util.List;

public class CreateProductConsoleRunner {

    public static void main(String[] args) {
        System.out.println("=== TradeSpot CLI: Prueba de creación de producto ===");

        try {
            var validator = new CreateProductDtoValidator();
            var dtoMapper = new CreateProductDtoMapper();
            var persistenceMapper = new ProductPersistenceMapper();
            var repository = new ProductRepository(persistenceMapper);

            var createProductUseCase = new CreateProductUseCase(
                    validator,
                    dtoMapper,
                    repository
            );

            // 2. Creación del DTO de entrada
            CreateProductDTO createProductDTO = new CreateProductDTO(
                    "Nintendo Switch OLED",
                    "Incluye caja original, dock, Joy-Con blancos y funda de transporte.",
                    245.00,
                    ProductCondition.LIKE_NEW,
                    ProductCategory.TECHNOLOGY_AND_ELECTRONICS,
                    List.of(
                            "https://cdn.tradespot.com/switch-1.jpg",
                            "https://cdn.tradespot.com/switch-2.jpg"
                    ),
                    true,
                    ShippingWeight.FROM_1_TO_2_KG
            );

            // 3. Ejecución del caso de uso
            System.out.println("Ejecutando CreateProductUseCase...");
            createProductUseCase.execute(createProductDTO);

            // 4. Resultado por consola
            System.out.println("CASO DE USO EJECUTADO CORRECTAMENTE.");

        } catch (Exception e) {
            System.err.println("Error durante la ejecución del caso de uso: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 5. Cierre ordenado de Hibernate para finalizar el proceso JVM
            HibernateUtil.shutdown();
            System.out.println("=== Proceso finalizado ===");
        }
    }
}