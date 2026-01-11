package com.example.parkingapp.owner.service;

import com.example.parkingapp.dto.PageResponse;
import com.example.parkingapp.exception.NotFoundException;
import com.example.parkingapp.owner.dto.OwnerDto;
import com.example.parkingapp.owner.dto.UpsertOwnerRequest;
import com.example.parkingapp.owner.repository.OwnerRepository;
import com.example.parkingapp.util.SortParam;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerService {

  private static final int MAX_SIZE = 100;

  private static final Map<String, String> SORT_SQL = Map.of(
      "fullName", "o.full_name",
      "createdAt", "o.created_at"
  );

  private final OwnerRepository repo;

  public OwnerService(OwnerRepository repo) {
    this.repo = repo;
  }

  public PageResponse<OwnerDto> search(String query, int page, int size, String sortParam) {
    int safePage = Math.max(page, 0);
    int safeSize = clampSize(size);

    SortParam.Sort sort = SortParam.parse(sortParam, SORT_SQL.keySet(), "createdAt");
    String orderByExpr = SORT_SQL.getOrDefault(sort.field(), "o.created_at");

    long total = repo.count(query);
    var items = repo.findPage(query, safePage, safeSize, sort, orderByExpr);

    return new PageResponse<>(items, safePage, safeSize, total, PageResponse.totalPages(total, safeSize));
  }

  public OwnerDto get(long id) {
    return repo.findById(id).orElseThrow(() -> new NotFoundException("Владелец не найден: " + id));
  }

  @Transactional
  public OwnerDto create(UpsertOwnerRequest req) {
    long id = repo.insert(req.fullName(), req.phone());
    return get(id);
  }

  @Transactional
  public OwnerDto update(long id, UpsertOwnerRequest req) {
    int updated = repo.update(id, req.fullName(), req.phone());
    if (updated == 0) {
      throw new NotFoundException("Владелец не найден: " + id);
    }
    return get(id);
  }

  @Transactional
  public void delete(long id) {
    int deleted = repo.delete(id);
    if (deleted == 0) {
      throw new NotFoundException("Владелец не найден: " + id);
    }
  }

  private int clampSize(int size) {
    if (size <= 0) return 20;
    return Math.min(size, MAX_SIZE);
  }
}
