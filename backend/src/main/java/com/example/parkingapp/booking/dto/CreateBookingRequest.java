package com.example.parkingapp.booking.dto;

import jakarta.validation.constraints.Positive;

public record CreateBookingRequest(
    @Positive(message = "Идентификатор должен быть числом") long spotId,
    @Positive(message = "Идентификатор должен быть числом") long carId
) {}
