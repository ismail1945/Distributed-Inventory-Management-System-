package com.ismail.inventory.service;

import com.ismail.inventory.dto.WarehouseRequest;
import com.ismail.inventory.entity.Warehouse;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.exception.ResourceNotFoundException;
import com.ismail.inventory.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public Warehouse create(WarehouseRequest request) {
        if (warehouseRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Warehouse code already exists");
        }
        Warehouse warehouse = new Warehouse();
        mapRequestToWarehouse(request, warehouse);
        return warehouseRepository.save(warehouse);
    }

    public Warehouse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = getById(id);
        if (!warehouse.getCode().equals(request.getCode()) && warehouseRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Warehouse code already exists");
        }
        mapRequestToWarehouse(request, warehouse);
        return warehouseRepository.save(warehouse);
    }

    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
    }

    public List<Warehouse> getAll() {
        return warehouseRepository.findAll();
    }

    public void delete(Long id) {
        Warehouse warehouse = getById(id);
        warehouseRepository.delete(warehouse);
    }

    private void mapRequestToWarehouse(WarehouseRequest request, Warehouse warehouse) {
        warehouse.setCode(request.getCode().trim());
        warehouse.setName(request.getName().trim());
        warehouse.setLocation(request.getLocation().trim());
    }
}
