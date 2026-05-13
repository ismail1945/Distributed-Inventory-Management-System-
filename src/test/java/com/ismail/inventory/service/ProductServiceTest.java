package com.ismail.inventory.service;

import com.ismail.inventory.dto.ProductRequest;
import com.ismail.inventory.entity.Product;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createShouldRejectDuplicateSku() {
        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setSku("SKU-1");
        request.setCategory("Electronics");
        request.setPrice(BigDecimal.TEN);

        when(productRepository.existsBySku("SKU-1")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SKU");
    }

    @Test
    void searchShouldPassSanitizedFiltersAndPagination() {
        when(productRepository.search(eq("phone"), eq("electronics"), eq(BigDecimal.ONE), eq(BigDecimal.TEN), any()))
                .thenReturn(new PageImpl<>(List.of(new Product())));

        productService.search(" phone ", " electronics ", BigDecimal.ONE, BigDecimal.TEN, 1, 5);

        ArgumentCaptor<org.springframework.data.domain.Pageable> pageableCaptor = ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(productRepository).search(eq("phone"), eq("electronics"), eq(BigDecimal.ONE), eq(BigDecimal.TEN), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(5);
    }
}
