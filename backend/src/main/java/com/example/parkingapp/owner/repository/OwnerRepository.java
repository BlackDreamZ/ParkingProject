package com.example.parkingapp.owner.repository;

import com.example.parkingapp.owner.dto.OwnerDto;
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
public class OwnerRepository {

  private final JdbcTemplate jdbc;

  public OwnerRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  private static final RowMapper<OwnerDto> MAPPER = new RowMapper<>() {
    @Override
    public OwnerDto mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new OwnerDto(
          rs.getLong("id"),
          rs.getString("full_name"),
          rs.getString("phone"),
          rs.getObject("created_at", java.time.OffsetDateTime.class)
      );
    }
  };

  public long count(String query) {
    SqlParts parts = buildWhere(query);
    String sql = "SELECT COUNT(*) FROM owner o " + parts.where;
    return jdbc.queryForObject(sql, Long.class, parts.args.toArray());
  }

  public List<OwnerDto> findPage(String query, int page, int size, SortParam.Sort sort, String orderByExpr) {
    SqlParts parts = buildWhere(query);
    int offset = Math.max(page, 0) * size;

    String sql = """
        SELECT o.id, o.full_name, o.phone, o.created_at
        FROM owner o
        %s
        ORDER BY %s %s, o.id DESC
        LIMIT ? OFFSET ?
        """.formatted(parts.where, orderByExpr, sort.direction().name());

    List<Object> args = new ArrayList<>(parts.args);
    args.add(size);
    args.add(offset);

    return jdbc.query(sql, MAPPER, args.toArray());
  }

  public Optional<OwnerDto> findById(long id) {
    List<OwnerDto> rows = jdbc.query(
        "SELECT o.id, o.full_name, o.phone, o.created_at FROM owner o WHERE o.id = ?",
        MAPPER,
        id
    );
    return rows.stream().findFirst();
  }

  public long insert(String fullName, String phone) {
    Long id = jdbc.queryForObject(
        "INSERT INTO owner (full_name, phone) VALUES (?, ?) RETURNING id",
        Long.class,
        fullName,
        phone
    );
    return id == null ? -1L : id;
  }

  public int update(long id, String fullName, String phone) {
    return jdbc.update(
        "UPDATE owner SET full_name = ?, phone = ? WHERE id = ?",
        fullName, phone, id
    );
  }

  public int delete(long id) {
    return jdbc.update("DELETE FROM owner WHERE id = ?", id);
  }

  private record SqlParts(String where, List<Object> args) {}

  private SqlParts buildWhere(String query) {
    StringBuilder where = new StringBuilder("WHERE 1=1 ");
    List<Object> args = new ArrayList<>();
    if (query != null && !query.isBlank()) {
      where.append("AND o.full_name ILIKE ? ");
      args.add("%" + query.trim() + "%");
    }
    return new SqlParts(where.toString(), args);
  }
}
