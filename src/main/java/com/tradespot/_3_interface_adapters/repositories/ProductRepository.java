package com.tradespot._3_interface_adapters.repositories;

import com.tradespot._1_domain.entities.Product;
import com.tradespot._2_application.interfaces.IRepository;
import com.tradespot._3_interface_adapters.mappers.interfaces.IPersistenceMapper;
import com.tradespot._3_interface_adapters.persistence.hibernate.HibernateUtil;
import com.tradespot._3_interface_adapters.persistence.models.ProductModel;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class ProductRepository implements IRepository<Product> {

    private final IPersistenceMapper<Product, ProductModel> mapper;

    public ProductRepository(IPersistenceMapper<Product, ProductModel> mapper) {
        this.mapper = mapper;
    }

    @Override
    public void add(Product product) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            ProductModel model = mapper.toModel(product);
            session.persist(model);

            transaction.commit();
            product.setId(model.getId());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error al guardar el producto en la base de datos: " + e.getMessage(), e);
        }
    }
}
