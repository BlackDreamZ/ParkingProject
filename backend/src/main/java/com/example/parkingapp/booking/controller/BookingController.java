package com.example.parkingapp.booking.controller;

import com.example.parkingapp.booking.dto.BookingDto;
import com.example.parkingapp.booking.dto.CreateBookingRequest;
import com.example.parkingapp.booking.dto.PayBookingRequest;
import com.example.parkingapp.booking.service.BookingService;
import com.example.parkingapp.dto.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@Validated
public class BookingController {

  private final BookingService service;

  public BookingController(BookingService service) {
    this.service = service;
  }

  @GetMapping
  public PageResponse<BookingDto> search(
      @RequestParam(required = false) String plate,
      @RequestParam(required = false) String owner,
      @RequestParam(required = false) Boolean active,
      @RequestParam(required = false) Boolean paid,
      @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
      @RequestParam(defaultValue = "20") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size,
      @RequestParam(required = false) String sort
  ) {
    return service.search(plate, owner, active, paid, page, size, sort);
  }

  @PostMapping
  public BookingDto create(@RequestBody @Valid CreateBookingRequest req) {
    return service.create(req);
  }

  @PostMapping("/{id}/release")
  public BookingDto release(@PathVariable("id") long id) {
    return service.release(id);
  }

  @PostMapping("/{id}/pay")
  public BookingDto setPaid(@PathVariable("id") long id, @RequestBody @Valid PayBookingRequest req) {
    return service.setPaid(id, req.paid());
  }
}
