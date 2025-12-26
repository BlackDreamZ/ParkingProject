package com.example.parkingapp.car.controller;

import com.example.parkingapp.car.dto.CarDto;
import com.example.parkingapp.car.dto.UpsertCarRequest;
import com.example.parkingapp.car.service.CarService;
import com.example.parkingapp.dto.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cars")
@Validated
public class CarController {

  private final CarService service;

  public CarController(CarService service) {
    this.service = service;
  }

  @GetMapping
  public PageResponse<CarDto> search(
      @RequestParam(required = false) String plate,
      @RequestParam(required = false) String owner,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
      @RequestParam(required = false) String sort
  ) {
    return service.search(plate, owner, page, size, sort);
  }

  @GetMapping("/{id}")
  public CarDto get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  public CarDto create(@RequestBody @Valid UpsertCarRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public CarDto update(@PathVariable long id, @RequestBody @Valid UpsertCarRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}
