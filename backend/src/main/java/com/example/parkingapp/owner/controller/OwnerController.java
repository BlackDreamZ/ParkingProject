package com.example.parkingapp.owner.controller;

import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.owner.dto.OwnerDto;
import com.example.parkingapp.owner.dto.UpsertOwnerRequest;
import com.example.parkingapp.owner.service.OwnerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/owners")
@Validated
public class OwnerController {

  private final OwnerService service;

  public OwnerController(OwnerService service) {
    this.service = service;
  }

  @GetMapping
  public PageResponse<OwnerDto> search(
      @RequestParam(required = false) String query,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
      @RequestParam(required = false) String sort
  ) {
    return service.search(query, page, size, sort);
  }

  @GetMapping("/{id}")
  public OwnerDto get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  public OwnerDto create(@RequestBody @Valid UpsertOwnerRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public OwnerDto update(@PathVariable long id, @RequestBody @Valid UpsertOwnerRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}
