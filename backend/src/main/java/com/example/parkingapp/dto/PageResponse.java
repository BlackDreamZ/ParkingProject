package com.example.parkingapp.dto;

import java.util.List;

public record PageResponse<T>(
    List<T> items,
    int page,
    int size,
    long totalItems,
    int totalPages
) {

  public static int totalPages(long totalItems, int size) {
    if (size <= 0) return 0;
    return (int) ((totalItems + size - 1) / size);
  }
}
