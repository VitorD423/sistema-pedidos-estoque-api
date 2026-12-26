package br.com.vitordiego.pedidos.config;

import br.com.vitordiego.pedidos.usuario.PerfilUsuario;
import br.com.vitordiego.pedidos.usuario.Usuario;
import br.com.vitordiego.pedidos.usuario.UsuarioService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
    void deveBloquearAcessoSemAutenticacao() throws Exception {

        mockMvc.perform(get("/produtos")
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void operadorPodeConsultarProdutos() throws Exception {

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void operadorNaoPodeConsultarRelatorios() throws Exception {

        mockMvc.perform(get("/relatorios/vendas/total"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administradorPodeConsultarRelatorios() throws Exception {

        mockMvc.perform(get("/relatorios/vendas/total"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void operadorNaoPodeCadastrarUsuarios() throws Exception {

        mockMvc.perform(post("/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "login": "novo.operador",
                                    "senha": "SenhaSomenteTeste123"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deveBloquearCadastroSemCsrf() throws Exception {

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "login": "novo.operador",
                                    "senha": "SenhaSomenteTeste123"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administradorPodeCadastrarOperador() throws Exception {

        mockMvc.perform(post("/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "login": "novo.operador",
                                    "senha": "SenhaSomenteTeste123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("OPERADOR"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveAutenticarComSenhaCorreta() throws Exception {

        String senha = "SenhaSomenteTeste123";

        Usuario usuario = usuarioService.cadastrar(
                "operador.teste",
                senha,
                PerfilUsuario.OPERADOR
        );

        assertNotEquals(senha, usuario.getSenhaHash());

        assertTrue(passwordEncoder.matches(
                senha, usuario.getSenhaHash()));

        mockMvc.perform(formLogin()
                        .user("operador.teste")
                        .password(senha))
                .andExpect(authenticated()
                        .withUsername("operador.teste"));
    }

    @Test
    void naoDeveAutenticarComSenhaIncorreta() throws Exception {

        usuarioService.cadastrar(
                "operador.teste",
                "SenhaSomenteTeste123",
                PerfilUsuario.OPERADOR
        );

        mockMvc.perform(formLogin()
                        .user("operador.teste")
                        .password("SenhaIncorreta"))
                .andExpect(unauthenticated());
    }
}