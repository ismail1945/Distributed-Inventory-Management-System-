package com.ismail.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WarehouseRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotBlank
    private String location;
}
