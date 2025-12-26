package com.example.parkingapp.spot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpsertParkingSpotRequest(
    @NotBlank(message = "code is required")
    @Size(max = 50, message = "code max length is 50")
    String code,

    @NotBlank(message = "address is required")
    @Size(max = 255, message = "address max length is 255")
    String address,

    @NotNull(message = "isActive is required")
    Boolean isActive,

    String note
) {}
