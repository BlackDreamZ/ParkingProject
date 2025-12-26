package com.example.parkingapp.car.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpsertCarRequest(
    @NotBlank(message = "plate is required")
    @Size(max = 20, message = "plate max length is 20")
    String plate,

    @Size(max = 120, message = "model max length is 120")
    String model,

    @Positive(message = "ownerId must be positive")
    long ownerId
) {}
