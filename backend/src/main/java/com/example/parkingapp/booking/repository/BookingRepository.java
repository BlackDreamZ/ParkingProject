package com.example.parkingapp.booking.repository;

import com.example.parkingapp.booking.dto.BookingDto;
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
public class BookingRepository {

  private final JdbcTemplate jdbc;

  public BookingRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final RowMapper<BookingDto> BOOKING_MAPPER = new RowMapper<>() {
    @Override
    public BookingDto mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new BookingDto(
          rs.getLong("id"),
          rs.getLong("spot_id"),
          rs.getString("spot_code"),
          rs.getString("spot_address"),
          rs.getLong("car_id"),
          rs.getString("plate"),
          rs.getLong("owner_id"),
          rs.getString("owner_full_name"),
          rs.getObject("start_ts", java.time.OffsetDateTime.class),
          rs.getObject("end_ts", java.time.OffsetDateTime.class),
          rs.getBoolean("active"),
          rs.getBoolean("paid")
      );
    }
  };

  public long count(String plate, String owner, Boolean active, Boolean paid) {
    SqlParts parts = buildWhere(plate, owner, active, paid);
    String sql = """
        SELECT COUNT(*)
        FROM booking b
        JOIN car c ON c.id = b.car_id
        JOIN owner o ON o.id = c.owner_id
        JOIN parking_spot s ON s.id = b.spot_id
        %s
        """.formatted(parts.where);
    return jdbc.queryForObject(sql, Long.class, parts.args.toArray());
  }

  public List<BookingDto> findPage(
      String plate,
      String owner,
      Boolean active,
      Boolean paid,
      int page,
      int size,
      SortParam.Sort sort,
      String orderBySqlExpr
  ) {
    SqlParts parts = buildWhere(plate, owner, active, paid);
    int offset = Math.max(page, 0) * size;

    String sql = """
        SELECT
          b.id,
          b.spot_id,
          s.code AS spot_code,
          s.address AS spot_address,
          b.car_id,
          c.plate,
          o.id AS owner_id,
          o.full_name AS owner_full_name,
          b.start_ts,
          b.end_ts,
          b.active,
          b.paid
        FROM booking b
        JOIN car c ON c.id = b.car_id
        JOIN owner o ON o.id = c.owner_id
        JOIN parking_spot s ON s.id = b.spot_id
        %s
        ORDER BY %s %s, b.id DESC
        LIMIT ? OFFSET ?
        """.formatted(parts.where, orderBySqlExpr, sort.direction().name());

    List<Object> args = new ArrayList<>(parts.args);
    args.add(size);
    args.add(offset);

    return jdbc.query(sql, BOOKING_MAPPER, args.toArray());
  }

  public Optional<BookingDto> findById(long id) {
    String sql = """
        SELECT
          b.id,
          b.spot_id,
          s.code AS spot_code,
          s.address AS spot_address,
          b.car_id,
          c.plate,
          o.id AS owner_id,
          o.full_name AS owner_full_name,
          b.start_ts,
          b.end_ts,
          b.active,
          b.paid
        FROM booking b
        JOIN car c ON c.id = b.car_id
        JOIN owner o ON o.id = c.owner_id
        JOIN parking_spot s ON s.id = b.spot_id
        WHERE b.id = ?
        """;
    List<BookingDto> rows = jdbc.query(sql, BOOKING_MAPPER, id);
    return rows.stream().findFirst();
  }

  public boolean existsSpot(long spotId) {
    List<Integer> rows = jdbc.query("SELECT 1 FROM parking_spot WHERE id = ?", (rs, rn) -> rs.getInt(1), spotId);
    return !rows.isEmpty();
  }

  public boolean existsCar(long carId) {
    List<Integer> rows = jdbc.query("SELECT 1 FROM car WHERE id = ?", (rs, rn) -> rs.getInt(1), carId);
    return !rows.isEmpty();
  }

  public long insert(long spotId, long carId) {
    Long id = jdbc.queryForObject(
        "INSERT INTO booking (spot_id, car_id) VALUES (?, ?) RETURNING id",
        Long.class,
        spotId, carId
    );
    return id == null ? -1L : id;
  }

  public int release(long bookingId) {
    return jdbc.update(
        "UPDATE booking SET active = false, end_ts = now() WHERE id = ? AND active = true",
        bookingId
    );
  }

  public int setPaid(long bookingId, boolean paid) {
    return jdbc.update(
        "UPDATE booking SET paid = ? WHERE id = ?",
        paid, bookingId
    );
  }

  public Optional<Boolean> findActiveFlag(long bookingId) {
    List<Boolean> rows = jdbc.query("SELECT active FROM booking WHERE id = ?", (rs, rn) -> rs.getBoolean(1), bookingId);
    return rows.stream().findFirst();
  }

  private record SqlParts(String where, List<Object> args) {}

  private SqlParts buildWhere(String plate, String owner, Boolean active, Boolean paid) {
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
    if (active != null) {
      where.append("AND b.active = ? ");
      args.add(active);
    }
    if (paid != null) {
      where.append("AND b.paid = ? ");
      args.add(paid);
    }
    return new SqlParts(where.toString(), args);
  }
}
