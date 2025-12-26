package com.example.parkingapp.dto;

import java.util.List;

/**
 * Generic page wrapper for list endpoints.
 * Page is 0-based.
 */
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
