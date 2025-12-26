package com.example.parkingapp.spot.dto;

import java.time.OffsetDateTime;

public record ParkingSpotDto(
    long id,
    String code,
    String address,
    boolean isActive,
    String note,
    OffsetDateTime createdAt
) {}
