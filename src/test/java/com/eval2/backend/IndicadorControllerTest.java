package com.eval2.backend;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(IndicadorController.class)
class IndicadorControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private IndicadorRepository indicadorRepository;

  @Test
  void listaIndicadores() throws Exception {
    when(indicadorRepository.findAll())
        .thenReturn(
            List.of(
                new IndicadorResponse(
                    1L, "Ventas", "Demo", 100d, 200d, "2026-05-13")));

    mockMvc
        .perform(get("/api/indicadores"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].categoria").value("Ventas"))
        .andExpect(jsonPath("$[0].nombre").value("Demo"));
  }
}
