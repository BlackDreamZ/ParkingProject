package com.example.parkingapp.car.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpsertCarRequest(
    @NotBlank(message = "Госномер обязателен")
    @Size(max = 20, message = "Максимальная длина регистрационного знака 20")
    String plate,

    @Size(max = 120, message = "Максимальная длина модели 120")
    String model,

    @Positive(message = "Идентификатор должен быть числом")
    long ownerId
) {}
