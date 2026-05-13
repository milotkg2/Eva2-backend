package com.eval2.backend;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class IndicadorRepository {

  private final JdbcTemplate jdbcTemplate;

  public IndicadorRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public List<IndicadorResponse> findAll() {
    return jdbcTemplate.query(
        """
        SELECT id, categoria, nombre, valor, meta, actualizado
        FROM indicador
        ORDER BY id
        """,
        (rs, row) ->
            new IndicadorResponse(
                rs.getLong("id"),
                rs.getString("categoria"),
                rs.getString("nombre"),
                rs.getDouble("valor"),
                rs.getDouble("meta"),
                rs.getString("actualizado")));
  }
}
