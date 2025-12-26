package com.example.parkingapp.spot.repository;

import com.example.parkingapp.spot.dto.ParkingSpotDto;
import com.example.parkingapp.util.SortParam;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ParkingSpotRepository {

  private final JdbcTemplate jdbc;

  public ParkingSpotRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final RowMapper<ParkingSpotDto> MAPPER = new RowMapper<>() {
    @Override
    public ParkingSpotDto mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new ParkingSpotDto(
          rs.getLong("id"),
          rs.getString("code"),
          rs.getString("address"),
          rs.getBoolean("is_active"),
          rs.getString("note"),
          rs.getObject("created_at", java.time.OffsetDateTime.class)
      );
    }
  };

  public long count(String query, Boolean active) {
    SqlParts parts = buildWhere(query, active);
    String sql = "SELECT COUNT(*) FROM parking_spot s " + parts.where;
    return jdbc.queryForObject(sql, Long.class, parts.args.toArray());
  }

  public List<ParkingSpotDto> findPage(String query, Boolean active, int page, int size, SortParam.Sort sort, String orderByExpr) {
    SqlParts parts = buildWhere(query, active);
    int offset = Math.max(page, 0) * size;

    String sql = """
        SELECT s.id, s.code, s.address, s.is_active, s.note, s.created_at
        FROM parking_spot s
        %s
        ORDER BY %s %s, s.id DESC
        LIMIT ? OFFSET ?
        """.formatted(parts.where, orderByExpr, sort.direction().name());

    List<Object> args = new ArrayList<>(parts.args);
    args.add(size);
    args.add(offset);

    return jdbc.query(sql, MAPPER, args.toArray());
  }

  public Optional<ParkingSpotDto> findById(long id) {
    List<ParkingSpotDto> rows = jdbc.query(
        "SELECT s.id, s.code, s.address, s.is_active, s.note, s.created_at FROM parking_spot s WHERE s.id = ?",
        MAPPER,
        id
    );
    return rows.stream().findFirst();
  }

  public long insert(String code, String address, boolean isActive, String note) {
    Long id = jdbc.queryForObject(
        "INSERT INTO parking_spot (code, address, is_active, note) VALUES (?, ?, ?, ?) RETURNING id",
        Long.class,
        code, address, isActive, note
    );
    return id == null ? -1L : id;
  }

  public int update(long id, String code, String address, boolean isActive, String note) {
    return jdbc.update(
        "UPDATE parking_spot SET code = ?, address = ?, is_active = ?, note = ? WHERE id = ?",
        code, address, isActive, note, id
    );
  }

  public int delete(long id) {
    return jdbc.update("DELETE FROM parking_spot WHERE id = ?", id);
  }

  private record SqlParts(String where, List<Object> args) {}

  private SqlParts buildWhere(String query, Boolean active) {
    StringBuilder where = new StringBuilder("WHERE 1=1 ");
    List<Object> args = new ArrayList<>();

    if (query != null && !query.isBlank()) {
      where.append("AND (s.code ILIKE ? OR s.address ILIKE ?) ");
      String like = "%" + query.trim() + "%";
      args.add(like);
      args.add(like);
    }
    if (active != null) {
      where.append("AND s.is_active = ? ");
      args.add(active);
    }
    return new SqlParts(where.toString(), args);
  }
}
