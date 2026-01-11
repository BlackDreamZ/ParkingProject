package com.example.parkingapp.spot.service;

import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.exception.ConflictException;
import com.example.parkingapp.exception.NotFoundException;
import com.example.parkingapp.spot.dto.ParkingSpotDto;
import com.example.parkingapp.spot.dto.UpsertParkingSpotRequest;
import com.example.parkingapp.spot.repository.ParkingSpotRepository;
import com.example.parkingapp.util.Integrity;
import com.example.parkingapp.util.SortParam;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingSpotService {

  private static final int MAX_SIZE = 100;

  private static final Map<String, String> SORT_SQL = Map.of(
      "code", "s.code",
      "address", "s.address",
      "createdAt", "s.created_at",
      "isActive", "s.is_active"
  );

  private final ParkingSpotRepository repo;

  public ParkingSpotService(ParkingSpotRepository repo) {
    this.repo = repo;
  }

  public PageResponse<ParkingSpotDto> search(String query, Boolean active, int page, int size, String sortParam) {
    int safePage = Math.max(page, 0);
    int safeSize = clampSize(size);

    SortParam.Sort sort = SortParam.parse(sortParam, SORT_SQL.keySet(), "createdAt");
    String orderByExpr = SORT_SQL.getOrDefault(sort.field(), "s.created_at");

    long total = repo.count(query, active);
    var items = repo.findPage(query, active, safePage, safeSize, sort, orderByExpr);

    return new PageResponse<>(items, safePage, safeSize, total, PageResponse.totalPages(total, safeSize));
  }

  public ParkingSpotDto get(long id) {
    return repo.findById(id).orElseThrow(() -> new NotFoundException("Парковочное место не найдено: " + id));
  }

  @Transactional
  public ParkingSpotDto create(UpsertParkingSpotRequest req) {
    try {
      long id = repo.insert(req.code(), req.address(), req.isActive(), req.note());
      return get(id);
    } catch (DataIntegrityViolationException e) {
      throw conflictFromIntegrity(e);
    }
  }

  @Transactional
  public ParkingSpotDto update(long id, UpsertParkingSpotRequest req) {
    try {
      int updated = repo.update(id, req.code(), req.address(), req.isActive(), req.note());
      if (updated == 0) throw new NotFoundException("Парковочное место не найдено: " + id);
      return get(id);
    } catch (DataIntegrityViolationException e) {
      throw conflictFromIntegrity(e);
    }
  }

  @Transactional
  public void delete(long id) {
    int deleted = repo.delete(id);
    if (deleted == 0) {
      throw new NotFoundException("Парковочное место не найдено: " + id);
    }
  }

  private int clampSize(int size) {
    if (size <= 0) return 20;
    return Math.min(size, MAX_SIZE);
  }

  private ConflictException conflictFromIntegrity(DataIntegrityViolationException e) {
    String msg = Integrity.rootMessage(e);
    if (msg.contains("uq_parking_spot_code")) {
      return new ConflictException("Код парковочного места должен быть уникальным");
    }
    return new ConflictException("Нельзя сохранить парковочное место из-за конфликта");
  }
}
