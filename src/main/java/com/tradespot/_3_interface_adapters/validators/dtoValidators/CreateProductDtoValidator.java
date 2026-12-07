package com.tradespot._3_interface_adapters.validators; // Ajusta el paquete según tu estructura

import com.tradespot._2_application.DTOs.CreateProductDTO;
import com.tradespot._2_application.interfaces.IDtoValidator;

public class CreateProductDtoValidator implements IDtoValidator<CreateProductDTO> {

    private static final int MAX_DESCRIPTION_LENGTH = 640;

    @Override
    public boolean validateProductDTO(CreateProductDTO dto) {
        if (dto == null) { return false; }

        // Validar que el nombre no sea nulo ni esté vacío o solo con espacios
        if (dto.name() == null || dto.name().isBlank()) {
            return false;
        }

        // Validar que la descripción no esté vacía y no supere los 640 caracteres
        if (dto.description() == null || dto.description().isBlank()) {
            return false;
        }
        if (dto.description().length() > MAX_DESCRIPTION_LENGTH) {
            return false;
        }

        // Validar que el precio es un número válido (no NaN ni infinito)
        if (Double.isNaN(dto.price()) || Double.isInfinite(dto.price())) {
            return false;
        }

        return true;
    }
}