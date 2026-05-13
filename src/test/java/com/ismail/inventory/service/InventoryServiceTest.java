package com.ismail.inventory.service;

import com.ismail.inventory.dto.InventoryAdjustmentRequest;
import com.ismail.inventory.entity.Inventory;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductService productService;

    @Mock
    private WarehouseService warehouseService;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void adjustShouldRejectNegativeStock() {
        InventoryAdjustmentRequest request = new InventoryAdjustmentRequest();
        request.setProductId(1L);
        request.setWarehouseId(2L);
        request.setDelta(-5);

        Inventory inventory = new Inventory();
        inventory.setQuantity(2);

        when(inventoryRepository.findByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> inventoryService.adjust(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void adjustShouldUpdateQuantityWhenStockRemainsPositive() {
        InventoryAdjustmentRequest request = new InventoryAdjustmentRequest();
        request.setProductId(1L);
        request.setWarehouseId(2L);
        request.setDelta(3);

        Inventory inventory = new Inventory();
        inventory.setQuantity(4);

        when(inventoryRepository.findByProductIdAndWarehouseId(1L, 2L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventory updated = inventoryService.adjust(request);

        assertThat(updated.getQuantity()).isEqualTo(7);
        verify(inventoryRepository).save(inventory);
    }
}
