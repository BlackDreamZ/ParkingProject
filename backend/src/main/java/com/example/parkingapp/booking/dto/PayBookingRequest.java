package com.example.parkingapp.booking.dto;

import jakarta.validation.constraints.NotNull;

public record PayBookingRequest(
    @NotNull(message = "Оплата обязательна") Boolean paid
) {}
