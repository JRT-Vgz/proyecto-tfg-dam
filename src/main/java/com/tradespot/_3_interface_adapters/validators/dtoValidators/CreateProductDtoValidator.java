package com.tradespot._3_interface_adapters.validators.dtoValidators;

import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;

public class CreateProductDtoValidator implements IDtoValidator<CreateProductDTO> {

    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 640;

    @Override
    public boolean validateDTO(CreateProductDTO dto) {
        if (dto == null) {
            return false;
        }

        // Validar nombre: obligatorio, no vacío y máximo 50 caracteres
        if (dto.name() == null || dto.name().isBlank() || dto.name().length() > MAX_NAME_LENGTH) {
            return false;
        }

        // Validar descripción: opcional (puede ser null), pero si existe, máximo 640 caracteres
        if (dto.description() != null && dto.description().length() > MAX_DESCRIPTION_LENGTH) {
            return false;
        }

        // Validar precio: número real válido y no negativo
        if (Double.isNaN(dto.price()) || Double.isInfinite(dto.price()) || dto.price() < 0) {
            return false;
        }

        // Validar categoría: obligatoria para determinar si admite atributos físicos
        if (dto.category() == null) {
            return false;
        }

        // Validar coherencia entre categoría (física vs no física), condición y envío
        if (!dto.category().supportsPhysicalAttributes()) {
            if (dto.condition() != null || dto.shippingAvailable() || dto.shippingWeight() != null) {
                return false;
            }
        } else {
            if (dto.condition() == null) {
                return false;
            }
        }

        // Validar coherencia logística: si hay envío, el peso es obligatorio; si no, debe ser null
        if (dto.shippingAvailable() && dto.shippingWeight() == null) {
            return false;
        }
        if (!dto.shippingAvailable() && dto.shippingWeight() != null) {
            return false;
        }

        // Validar que ninguna URL de imagen dentro de la lista sea nula o en blanco
        if (dto.imageUrls() != null) {
            for (String url : dto.imageUrls()) {
                if (url == null || url.isBlank()) {
                    return false;
                }
            }
        }

        return true;
    }
}