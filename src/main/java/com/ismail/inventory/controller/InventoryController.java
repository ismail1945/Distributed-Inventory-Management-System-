package com.ismail.inventory.controller;

import com.ismail.inventory.dto.InventoryAdjustmentRequest;
import com.ismail.inventory.dto.InventoryRequest;
import com.ismail.inventory.entity.Inventory;
import com.ismail.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Inventory upsert(@Valid @RequestBody InventoryRequest request) {
        return inventoryService.upsert(request);
    }

    @PatchMapping("/adjust")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Inventory adjust(@Valid @RequestBody InventoryAdjustmentRequest request) {
        return inventoryService.adjust(request);
    }

    @GetMapping
    public Inventory get(@RequestParam Long productId, @RequestParam Long warehouseId) {
        return inventoryService.get(productId, warehouseId);
    }
}
