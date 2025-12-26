package com.example.parkingapp.owner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertOwnerRequest(
    @NotBlank(message = "Полное имя обязательно")
    @Size(max = 200, message = "Максимальная длина ФИО 200")
    String fullName,

    @Size(max = 50, message = "Максимальная длина номера 50")
    String phone
) {}
