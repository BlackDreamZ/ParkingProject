package com.example.parkingapp.booking.dto;

import jakarta.validation.constraints.NotNull;

public record PayBookingRequest(
    @NotNull(message = "paid is required") Boolean paid
) {}
