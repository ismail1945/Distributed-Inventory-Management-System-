package com.ismail.inventory.service;

import com.ismail.inventory.dto.InventoryAdjustmentRequest;
import com.ismail.inventory.dto.InventoryRequest;
import com.ismail.inventory.entity.Inventory;
import com.ismail.inventory.entity.Product;
import com.ismail.inventory.entity.Warehouse;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.exception.ResourceNotFoundException;
import com.ismail.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductService productService;
    private final WarehouseService warehouseService;

    public Inventory upsert(InventoryRequest request) {
        Product product = productService.getById(request.getProductId());
        Warehouse warehouse = warehouseService.getById(request.getWarehouseId());

        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                .orElseGet(Inventory::new);
        inventory.setProduct(product);
        inventory.setWarehouse(warehouse);
        inventory.setQuantity(request.getQuantity());
        inventory.setReorderLevel(request.getReorderLevel());
        return inventoryRepository.save(inventory);
    }

    public Inventory adjust(InventoryAdjustmentRequest request) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product and warehouse"));

        int updated = inventory.getQuantity() + request.getDelta();
        if (updated < 0) {
            throw new BadRequestException("Insufficient stock for adjustment");
        }
        inventory.setQuantity(updated);
        return inventoryRepository.save(inventory);
    }

    public Inventory get(Long productId, Long warehouseId) {
        return inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product and warehouse"));
    }
}
