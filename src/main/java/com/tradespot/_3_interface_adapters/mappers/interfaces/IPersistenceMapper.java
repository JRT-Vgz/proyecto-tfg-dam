package com.tradespot._3_interface_adapters.mappers.interfaces;

public interface IPersistenceMapper<TEntity, TModel> {
    TModel toModel(TEntity entity);
    TEntity toEntity(TModel model);
}
