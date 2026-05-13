package com.ismail.inventory.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldRejectPriceBelowMinimum() {
        ProductRequest request = new ProductRequest();
        request.setName("Phone");
        request.setSku("SKU-123");
        request.setCategory("Electronics");
        request.setPrice(new BigDecimal("0.001"));

        var violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> "price".equals(v.getPropertyPath().toString())
                        && v.getMessage().contains("at least 0.01"));
    }
}
