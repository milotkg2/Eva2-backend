package com.eval2.backend;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IndicadorController {

  private final IndicadorRepository indicadorRepository;

  public IndicadorController(IndicadorRepository indicadorRepository) {
    this.indicadorRepository = indicadorRepository;
  }

  @GetMapping("/indicadores")
  public List<IndicadorResponse> listar() {
    return indicadorRepository.findAll();
  }
}
