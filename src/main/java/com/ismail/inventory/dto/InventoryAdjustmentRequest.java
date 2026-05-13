package com.ismail.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryAdjustmentRequest {

    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    private int delta;
}
