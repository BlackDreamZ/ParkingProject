package com.example.parkingapp.car.repository;

import com.example.parkingapp.car.dto.CarDto;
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
public class CarRepository {

  private final JdbcTemplate jdbc;

  public CarRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final RowMapper<CarDto> MAPPER = new RowMapper<>() {
    @Override
    public CarDto mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new CarDto(
          rs.getLong("id"),
          rs.getString("plate"),
          rs.getString("model"),
          rs.getLong("owner_id"),
          rs.getString("owner_full_name"),
          rs.getObject("created_at", java.time.OffsetDateTime.class)
      );
    }
  };

  public boolean ownerExists(long ownerId) {
    List<Integer> rows = jdbc.query("SELECT 1 FROM owner WHERE id = ?", (rs, rn) -> rs.getInt(1), ownerId);
    return !rows.isEmpty();
  }

  public long count(String plate, String owner) {
    SqlParts parts = buildWhere(plate, owner);
    String sql = """
        SELECT COUNT(*)
        FROM car c
        JOIN owner o ON o.id = c.owner_id
        %s
        """.formatted(parts.where);
    return jdbc.queryForObject(sql, Long.class, parts.args.toArray());
  }

  public List<CarDto> findPage(String plate, String owner, int page, int size, SortParam.Sort sort, String orderByExpr) {
    SqlParts parts = buildWhere(plate, owner);
    int offset = Math.max(page, 0) * size;

    String sql = """
        SELECT
          c.id,
          c.plate,
          c.model,
          c.owner_id,
          o.full_name AS owner_full_name,
          c.created_at
        FROM car c
        JOIN owner o ON o.id = c.owner_id
        %s
        ORDER BY %s %s, c.id DESC
        LIMIT ? OFFSET ?
        """.formatted(parts.where, orderByExpr, sort.direction().name());

    List<Object> args = new ArrayList<>(parts.args);
    args.add(size);
    args.add(offset);

    return jdbc.query(sql, MAPPER, args.toArray());
  }

  public Optional<CarDto> findById(long id) {
    String sql = """
        SELECT
          c.id,
          c.plate,
          c.model,
          c.owner_id,
          o.full_name AS owner_full_name,
          c.created_at
        FROM car c
        JOIN owner o ON o.id = c.owner_id
        WHERE c.id = ?
        """;
    List<CarDto> rows = jdbc.query(sql, MAPPER, id);
    return rows.stream().findFirst();
  }

  public long insert(String plate, String model, long ownerId) {
    Long id = jdbc.queryForObject(
        "INSERT INTO car (plate, model, owner_id) VALUES (?, ?, ?) RETURNING id",
        Long.class,
        plate, model, ownerId
    );
    return id == null ? -1L : id;
  }

  public int update(long id, String plate, String model, long ownerId) {
    return jdbc.update(
        "UPDATE car SET plate = ?, model = ?, owner_id = ? WHERE id = ?",
        plate, model, ownerId, id
    );
  }

  public int delete(long id) {
    return jdbc.update("DELETE FROM car WHERE id = ?", id);
  }

  private record SqlParts(String where, List<Object> args) {}

  private SqlParts buildWhere(String plate, String owner) {
    StringBuilder where = new StringBuilder("WHERE 1=1 ");
    List<Object> args = new ArrayList<>();

    if (plate != null && !plate.isBlank()) {
      where.append("AND c.plate ILIKE ? ");
      args.add("%" + plate.trim() + "%");
    }
    if (owner != null && !owner.isBlank()) {
      where.append("AND o.full_name ILIKE ? ");
      args.add("%" + owner.trim() + "%");
    }
    return new SqlParts(where.toString(), args);
  }
}
