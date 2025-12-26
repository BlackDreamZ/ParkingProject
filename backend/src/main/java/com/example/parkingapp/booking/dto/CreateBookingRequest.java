package com.example.parkingapp.booking.dto;

import jakarta.validation.constraints.Positive;

public record CreateBookingRequest(
    @Positive(message = "spotId must be positive") long spotId,
    @Positive(message = "carId must be positive") long carId
) {}
