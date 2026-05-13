package com.eval2.backend;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

  private final JdbcTemplate jdbcTemplate;

  public HealthController(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @GetMapping("/health")
  public Map<String, Object> health() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("empresa", "Innovatech Chile");
    body.put("etapa", "2 — despliegue aplicación sobre infraestructura EP1");
    body.put("marca", "Lumina Retail");
    body.put("status", "ok");
    body.put("service", "backend");
    try {
      Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
      body.put("db", one != null && one == 1 ? "up" : "unknown");
    } catch (Exception e) {
      body.put("db", "down");
      body.put("dbError", e.getClass().getSimpleName());
    }
    return body;
  }
}
