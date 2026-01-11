package com.example.parkingapp.owner.dto;

import java.time.OffsetDateTime;

public record OwnerDto(
    long id,
    String fullName,
    String phone,
    OffsetDateTime createdAt
) {}
