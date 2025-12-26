package com.example.parkingapp.car.service;

import com.example.parkingapp.car.dto.CarDto;
import com.example.parkingapp.car.dto.UpsertCarRequest;
import com.example.parkingapp.car.repository.CarRepository;
import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.exception.ConflictException;
import com.example.parkingapp.exception.NotFoundException;
import com.example.parkingapp.util.Integrity;
import com.example.parkingapp.util.SortParam;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarService {

  private static final int MAX_SIZE = 100;

  private static final Map<String, String> SORT_SQL = Map.of(
      "plate", "c.plate",
      "createdAt", "c.created_at",
      "ownerFullName", "o.full_name"
  );

  private final CarRepository repo;

  public CarService(CarRepository repo) {
    this.repo = repo;
  }

  public PageResponse<CarDto> search(String plate, String owner, int page, int size, String sortParam) {
    int safePage = Math.max(page, 0);
    int safeSize = clampSize(size);

    SortParam.Sort sort = SortParam.parse(sortParam, SORT_SQL.keySet(), "createdAt");
    String orderByExpr = SORT_SQL.getOrDefault(sort.field(), "c.created_at");

    long total = repo.count(plate, owner);
    var items = repo.findPage(plate, owner, safePage, safeSize, sort, orderByExpr);

    return new PageResponse<>(items, safePage, safeSize, total, PageResponse.totalPages(total, safeSize));
  }

  public CarDto get(long id) {
    return repo.findById(id).orElseThrow(() -> new NotFoundException("Машина не найдена: " + id));
  }

  @Transactional
  public CarDto create(UpsertCarRequest req) {
    ensureOwner(req.ownerId());
    try {
      long id = repo.insert(req.plate(), req.model(), req.ownerId());
      return get(id);
    } catch (DataIntegrityViolationException e) {
      throw conflictFromIntegrity(e);
    }
  }

  @Transactional
  public CarDto update(long id, UpsertCarRequest req) {
    ensureOwner(req.ownerId());
    try {
      int updated = repo.update(id, req.plate(), req.model(), req.ownerId());
      if (updated == 0) throw new NotFoundException("Машина не найдена: " + id);
      return get(id);
    } catch (DataIntegrityViolationException e) {
      throw conflictFromIntegrity(e);
    }
  }

  @Transactional
  public void delete(long id) {
    int deleted = repo.delete(id);
    if (deleted == 0) {
      throw new NotFoundException("Машина не найдена: " + id);
    }
  }

  private void ensureOwner(long ownerId) {
    if (!repo.ownerExists(ownerId)) {
      throw new NotFoundException("Владелец не найден: " + ownerId);
    }
  }

  private int clampSize(int size) {
    if (size <= 0) return 20;
    return Math.min(size, MAX_SIZE);
  }

  private ConflictException conflictFromIntegrity(DataIntegrityViolationException e) {
    String msg = Integrity.rootMessage(e);
    if (msg.contains("uq_car_plate")) {
      return new ConflictException("Госномер должен быть уникальным");
    }
    return new ConflictException("Невозможно сохранить машину из-за конфликта");
  }
}
