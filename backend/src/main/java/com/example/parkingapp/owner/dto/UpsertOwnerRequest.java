package com.example.parkingapp.owner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertOwnerRequest(
    @NotBlank(message = "fullName is required")
    @Size(max = 200, message = "fullName max length is 200")
    String fullName,

    @Size(max = 50, message = "phone max length is 50")
    String phone
) {}
