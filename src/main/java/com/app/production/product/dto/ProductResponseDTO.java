package com.app.production.product.dto;

public record ProductResponseDTO(Long id,
String productName,
Long companyId,
String companyName,
String customerName,
Long categoryId,
String categoryName,
String nafdacNumber,
java.math.BigDecimal unit,
java.math.BigDecimal price,
com.app.production.product.enums.Measurement measurement,
com.app.production.product.enums.ProductForm form,
Long customerId) {
}
