package com.example.parkingapp.booking.dto;

import java.time.OffsetDateTime;

/**
 * Flattened booking projection for UI.
 */
public record BookingDto(
    long id,
    long spotId,
    String spotCode,
    String spotAddress,
    long carId,
    String plate,
    long ownerId,
    String ownerFullName,
    OffsetDateTime startTs,
    OffsetDateTime endTs,
    boolean active,
    boolean paid
) {}
