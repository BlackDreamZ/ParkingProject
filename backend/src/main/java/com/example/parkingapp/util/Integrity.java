package com.example.parkingapp.util;

import org.springframework.dao.DataIntegrityViolationException;

public final class Integrity {
  private Integrity() {}

  public static String rootMessage(DataIntegrityViolationException e) {
    Throwable root = e;
    while (root.getCause() != null) root = root.getCause();
    return root.getMessage() == null ? "" : root.getMessage();
  }
}
