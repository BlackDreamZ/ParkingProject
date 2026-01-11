package com.example.parkingapp.spot.controller;

import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.spot.dto.ParkingSpotDto;
import com.example.parkingapp.spot.dto.UpsertParkingSpotRequest;
import com.example.parkingapp.spot.service.ParkingSpotService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/spots")
@Validated
public class ParkingSpotController {

  private final ParkingSpotService service;

  public ParkingSpotController(ParkingSpotService service) {
    this.service = service;
  }

  @GetMapping
  public PageResponse<ParkingSpotDto> search(
      @RequestParam(required = false) String query,
      @RequestParam(required = false) Boolean active,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
      @RequestParam(required = false) String sort
  ) {
    return service.search(query, active, page, size, sort);
  }

  @GetMapping("/{id}")
  public ParkingSpotDto get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  public ParkingSpotDto create(@RequestBody @Valid UpsertParkingSpotRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public ParkingSpotDto update(@PathVariable long id, @RequestBody @Valid UpsertParkingSpotRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}
