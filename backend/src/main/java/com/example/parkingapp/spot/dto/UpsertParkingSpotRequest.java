package com.example.parkingapp.spot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpsertParkingSpotRequest(
    @NotBlank(message = "Код обязателен")
    @Size(max = 50, message = "Максимальная длина кода 50")
    String code,

    @NotBlank(message = "Адрес обязателен")
    @Size(max = 255, message = "Максимальная длина адреса 255")
    String address,

    @NotNull(message = "isActive обязателен")
    Boolean isActive,

    String note
) {}
