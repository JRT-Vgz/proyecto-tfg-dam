package com.tradespot._3_interface_adapters.persistence.integrationTests;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._1_domain.enums.ProductCategory;
import com.tradespot._1_domain.enums.ProductCondition;
import com.tradespot._1_domain.enums.ShippingWeight;
import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;
import com.tradespot._2_application.interfaces.IMapper;
import com.tradespot._2_application.interfaces.IRepository;
import com.tradespot._2_application.useCases.createProductUseCases.CreateProductUseCase;
import com.tradespot._3_interface_adapters.mappers.dtoMappers.CreateProductDtoMapper;
import com.tradespot._3_interface_adapters.mappers.interfaces.IPersistenceMapper;
import com.tradespot._3_interface_adapters.mappers.persistenceMappers.ProductPersistenceMapper;
import com.tradespot._3_interface_adapters.persistence.hibernate.HibernateUtil;
import com.tradespot._3_interface_adapters.persistence.models.ProductModel;
import com.tradespot._3_interface_adapters.repositories.ProductRepository;
import com.tradespot._3_interface_adapters.validators.dtoValidators.CreateProductDtoValidator;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class CreateProductIntegrationTest {

    private static final String TEST_PRODUCT_NAME = "Bicicleta de montaña - TEST";

    @AfterEach
    void cleanUpTestData() {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            List<ProductModel> testProducts = session
                    .createQuery("FROM ProductModel WHERE name = :name", ProductModel.class)
                    .setParameter("name", TEST_PRODUCT_NAME)
                    .getResultList();

            for (ProductModel product : testProducts) {
                session.remove(product);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void shouldValidateMapAndPersistProductInMySQL() {
        IDtoValidator<CreateProductDTO> validator = new CreateProductDtoValidator();
        IMapper<CreateProductDTO, Product> dtoMapper = new CreateProductDtoMapper();
        IPersistenceMapper<Product, ProductModel> persistenceMapper = new ProductPersistenceMapper();
        IRepository<Product> productRepository = new ProductRepository(persistenceMapper);

        CreateProductUseCase useCase = new CreateProductUseCase(validator, dtoMapper, productRepository
        );

        CreateProductDTO dto = new CreateProductDTO(
                TEST_PRODUCT_NAME,
                "Cuadro de aluminio, frenos hidráulicos y poco uso",
                249.99,
                ProductCondition.LIKE_NEW,
                ProductCategory.SPORTS_AND_LEISURE,
                List.of("https://cdn.tradespot.com/bici1.jpg", "https://cdn.tradespot.com/bici2.jpg"),
                true,
                ShippingWeight.FROM_10_TO_20_KG
        );

        assertDoesNotThrow(() -> useCase.execute(dto));
    }
}