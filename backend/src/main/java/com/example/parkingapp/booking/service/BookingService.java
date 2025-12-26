package com.example.parkingapp.booking.service;

import com.example.parkingapp.booking.dto.BookingDto;
import com.example.parkingapp.booking.dto.CreateBookingRequest;
import com.example.parkingapp.booking.repository.BookingRepository;
import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.exception.BadRequestException;
import com.example.parkingapp.exception.ConflictException;
import com.example.parkingapp.exception.NotFoundException;
import com.example.parkingapp.util.Integrity;
import com.example.parkingapp.util.SortParam;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

  private static final int MAX_SIZE = 100;

  private static final Map<String, String> SORT_SQL = Map.of(
      "startTs", "b.start_ts",
      "endTs", "b.end_ts",
      "plate", "c.plate",
      "ownerFullName", "o.full_name",
      "spotCode", "s.code",
      "spotAddress", "s.address",
      "paid", "b.paid",
      "active", "b.active"
  );

  private final BookingRepository repo;

  public BookingService(BookingRepository repo) {
    this.repo = repo;
  }

  public PageResponse<BookingDto> search(
      String plate,
      String owner,
      Boolean active,
      Boolean paid,
      int page,
      int size,
      String sortParam
  ) {
    int safePage = Math.max(page, 0);
    int safeSize = clampSize(size);

    SortParam.Sort sort = SortParam.parse(sortParam, SORT_SQL.keySet(), "startTs");
    String orderByExpr = SORT_SQL.getOrDefault(sort.field(), "b.start_ts");

    long total = repo.count(plate, owner, active, paid);
    var items = repo.findPage(plate, owner, active, paid, safePage, safeSize, sort, orderByExpr);

    return new PageResponse<>(
        items,
        safePage,
        safeSize,
        total,
        PageResponse.totalPages(total, safeSize)
    );
  }

  @Transactional
  public BookingDto create(CreateBookingRequest req) {
    if (!repo.existsSpot(req.spotId())) {
      throw new NotFoundException("Parking spot not found: " + req.spotId());
    }
    if (!repo.existsCar(req.carId())) {
      throw new NotFoundException("Car not found: " + req.carId());
    }

    long bookingId;
    try {
      bookingId = repo.insert(req.spotId(), req.carId());
    } catch (DataIntegrityViolationException e) {
      throw conflictFromIntegrity(e);
    }

    return repo.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found after create: " + bookingId));
  }

  @Transactional
  public BookingDto release(long bookingId) {
    int updated = repo.release(bookingId);
    if (updated == 0) {
      var activeOpt = repo.findActiveFlag(bookingId);
      if (activeOpt.isEmpty()) {
        throw new NotFoundException("Booking not found: " + bookingId);
      }
      if (!activeOpt.get()) {
        throw new BadRequestException("Booking is already released: " + bookingId);
      }
      throw new BadRequestException("Cannot release booking: " + bookingId);
    }
    return repo.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
  }

  @Transactional
  public BookingDto setPaid(long bookingId, boolean paid) {
    int updated = repo.setPaid(bookingId, paid);
    if (updated == 0) {
      throw new NotFoundException("Booking not found: " + bookingId);
    }
    return repo.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
  }

  private int clampSize(int size) {
    if (size <= 0) return 20;
    return Math.min(size, MAX_SIZE);
  }

  private ConflictException conflictFromIntegrity(DataIntegrityViolationException e) {
    String msg = Integrity.rootMessage(e);
    if (msg.contains("uq_booking_spot_active")) {
      return new ConflictException("Parking spot already occupied");
    }
    if (msg.contains("uq_booking_car_active")) {
      return new ConflictException("Car already has an active booking");
    }
    return new ConflictException("Cannot create booking due to conflict");
  }
}
