package aylton.talla.pachas.farmasystem.model;

import java.math.BigDecimal;

public record Product(
        int id,
        String code,
        String name,
        int categoryId,
        String categoryName,
        int presentationId,
        String presentationName,
        BigDecimal price,
        int stock,
        String origin,
        boolean available,
        String status
) {
}