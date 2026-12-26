package br.com.vitordiego.pedidos.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class SessaoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void verificarBanco() {

        assertEquals(
                "PEDIDOS_TEST",
                jdbcTemplate.queryForObject(
                        "SELECT USER FROM dual",
                        String.class
                )
        );
    }

    @Test
    void deveGerarCookieCsrfSemAutenticacao() throws Exception {

        mockMvc.perform(get("/sessao/csrf"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void deveBloquearConsultaDeSessaoSemAutenticacao()
            throws Exception {

        mockMvc.perform(get("/sessao/usuario")
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "admin.teste", roles = "ADMIN")
    void deveRetornarSessaoDoAdministrador() throws Exception {

        mockMvc.perform(get("/sessao/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("admin.teste"))
                .andExpect(jsonPath("$.perfil").value("ADMIN"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    @WithMockUser(username = "operador.teste", roles = "OPERADOR")
    void deveRetornarSessaoDoOperador() throws Exception {

        mockMvc.perform(get("/sessao/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("operador.teste"))
                .andExpect(jsonPath("$.perfil").value("OPERADOR"));
    }
}