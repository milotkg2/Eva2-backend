package com.eval2.backend;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseSeed {

  @Bean
  ApplicationRunner seedIndicadores(JdbcTemplate jdbc) {
    return args -> {
      jdbc.execute(
          """
          CREATE TABLE IF NOT EXISTS indicador (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            categoria VARCHAR(64) NOT NULL,
            nombre VARCHAR(160) NOT NULL,
            valor DOUBLE NOT NULL,
            meta DOUBLE NOT NULL,
            actualizado VARCHAR(32) NOT NULL
          ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
          """);

      Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM indicador", Integer.class);
      if (count == null || count > 0) {
        return;
      }

      Object[][] filas = {
        {
          "Infra EP1",
          "Capas desplegadas en VPC laboratorio (web / app / datos)",
          3d,
          3d,
          "2026-05-13"
        },
        {
          "Marca Lumina",
          "Órdenes canal digital (hoy)",
          189d,
          220d,
          "2026-05-13"
        },
        {
          "Marca Lumina",
          "Ingreso neto canal digital (CLP)",
          8_420_000d,
          9_500_000d,
          "2026-05-13"
        },
        {
          "DevOps",
          "Ejecuciones pipeline CI/CD exitosas (7 días)",
          12d,
          15d,
          "2026-05-13"
        },
        {
          "DevOps",
          "Imágenes versionadas en Amazon ECR (repos)",
          2d,
          2d,
          "2026-05-13"
        },
        {
          "Operación",
          "Disponibilidad capa pública web (%)",
          99.2d,
          99.5d,
          "2026-05-13"
        },
      };

      for (Object[] f : filas) {
        jdbc.update(
            """
            INSERT INTO indicador (categoria, nombre, valor, meta, actualizado)
            VALUES (?,?,?,?,?)
            """,
            f[0],
            f[1],
            f[2],
            f[3],
            f[4]);
      }
    };
  }
}
