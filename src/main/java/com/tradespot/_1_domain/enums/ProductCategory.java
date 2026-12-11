package com.tradespot._1_domain.enums;

public enum ProductCategory {
    CARS,
    MOTORBIKES,
    FASHION_AND_ACCESSORIES,
    REAL_ESTATE,
    TECHNOLOGY_AND_ELECTRONICS,
    SPORTS_AND_LEISURE,
    HOME_AND_GARDEN,
    APPLIANCES,
    MOVIES_BOOKS_AND_MUSIC,
    COLLECTIBLES,
    KIDS_AND_BABIES,
    CONSTRUCTION_AND_RENOVATION,
    INDUSTRY_AND_AGRICULTURE,
    JOBS,
    SERVICES,
    OTHER;

    public boolean supportsPhysicalAttributes() {
        return this != REAL_ESTATE && this != JOBS && this != SERVICES;
    }
}