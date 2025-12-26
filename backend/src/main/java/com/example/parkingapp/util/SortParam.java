package com.example.parkingapp.util;

import java.util.Set;

/**
 * Parses sort parameter "field,dir" and validates field using allow-list.
 * Example: sort=startTs,desc
 */
public final class SortParam {

  public record Sort(String field, Direction direction) {}

  public enum Direction {
    ASC, DESC;

    public static Direction fromNullable(String dir) {
      if (dir == null || dir.isBlank()) return DESC;
      return "asc".equalsIgnoreCase(dir) ? ASC : DESC;
    }
  }

  private SortParam() {}

  public static Sort parse(String sortParam, Set<String> allowedFields, String defaultField) {
    if (sortParam == null || sortParam.isBlank()) {
      return new Sort(defaultField, Direction.DESC);
    }
    String[] parts = sortParam.split(",", 2);
    String field = parts[0].trim();
    String dir = parts.length > 1 ? parts[1].trim() : null;

    if (!allowedFields.contains(field)) {
      field = defaultField;
    }
    return new Sort(field, Direction.fromNullable(dir));
  }
}
