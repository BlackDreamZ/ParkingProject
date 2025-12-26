package com.example.parkingapp.car.dto;

import java.time.OffsetDateTime;

public record CarDto(
    long id,
    String plate,
    String model,
    long ownerId,
    String ownerFullName,
    OffsetDateTime createdAt
) {}
