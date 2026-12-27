package br.com.vitordiego.pedidos.config;

import br.com.vitordiego.pedidos.usuario.PerfilUsuario;
import br.com.vitordiego.pedidos.usuario.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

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
class AlteracaoSenhaIntegracaoTest {

    // Credenciais fictícias usadas exclusivamente nos testes.
    private static final String SENHA_ATUAL = "SenhaFicticiaAntes123";
    private static final String NOVA_SENHA = "SenhaFicticiaDepois456";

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
        assertEquals("PEDIDOS_TEST",
                jdbcTemplate.queryForObject(
                        "SELECT USER FROM dual", String.class));
    }

    @ParameterizedTest
    @EnumSource(PerfilUsuario.class)
    void deveAlterarPropriaSenhaEExigirNovoLogin(PerfilUsuario perfil)
            throws Exception {

        String login = cadastrarUsuario(perfil);
        MockHttpSession sessao = autenticar(login);
        MockHttpSession outraSessao = autenticar(login);

        String outroLogin = cadastrarUsuario(PerfilUsuario.OPERADOR);
        MockHttpSession sessaoOutroUsuario = autenticar(outroLogin);

        mockMvc.perform(requisicao(SENHA_ATUAL, NOVA_SENHA, NOVA_SENHA)
                        .session(sessao).with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertTrue(sessao.isInvalid());

        mockMvc.perform(get("/sessao/usuario")
                        .session(outraSessao)
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired"));
        assertTrue(outraSessao.isInvalid());

        mockMvc.perform(get("/sessao/usuario")
                        .session(sessaoOutroUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value(outroLogin));

        String hash = usuarioService.loadUserByUsername(login).getPassword();
        assertNotEquals(NOVA_SENHA, hash);
        assertTrue(passwordEncoder.matches(NOVA_SENHA, hash));
        assertFalse(passwordEncoder.matches(SENHA_ATUAL, hash));

        String outroHash = usuarioService
                .loadUserByUsername(outroLogin).getPassword();
        assertTrue(passwordEncoder.matches(SENHA_ATUAL, outroHash));

        mockMvc.perform(formLogin().user(login).password(SENHA_ATUAL))
                .andExpect(unauthenticated());
        mockMvc.perform(formLogin().user(login).password(NOVA_SENHA))
                .andExpect(authenticated().withUsername(login));
    }

    @Test
    void deveRejeitarSenhaAtualIncorreta() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.OPERADOR);
        MockHttpSession sessao = autenticar(login);

        mockMvc.perform(requisicao("SenhaIncorreta", NOVA_SENHA, NOVA_SENHA)
                        .session(sessao).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Senha atual incorreta"));

        assertFalse(sessao.isInvalid());
        assertSenhaOriginal(login);
    }

    @Test
    void deveRejeitarConfirmacaoDivergente() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.ADMIN);
        MockHttpSession sessao = autenticar(login);

        mockMvc.perform(requisicao(SENHA_ATUAL, NOVA_SENHA, "Diferente12345")
                        .session(sessao).with(csrf()))
                .andExpect(status().isBadRequest());

        assertSenhaOriginal(login);
    }

    @Test
    void deveRejeitarNovaSenhaCurta() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.OPERADOR);
        MockHttpSession sessao = autenticar(login);

        mockMvc.perform(requisicao(SENHA_ATUAL, "curta", "curta")
                        .session(sessao).with(csrf()))
                .andExpect(status().isBadRequest());

        assertSenhaOriginal(login);
    }

    @Test
    void deveRejeitarNovaSenhaAcimaDe72Bytes() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.OPERADOR);
        MockHttpSession sessao = autenticar(login);
        String longa = "á".repeat(37);

        mockMvc.perform(requisicao(SENHA_ATUAL, longa, longa)
                        .session(sessao).with(csrf()))
                .andExpect(status().isBadRequest());

        assertSenhaOriginal(login);
    }

    @Test
    void deveRejeitarReutilizacaoDaSenhaAtual() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.OPERADOR);
        MockHttpSession sessao = autenticar(login);

        mockMvc.perform(requisicao(SENHA_ATUAL, SENHA_ATUAL, SENHA_ATUAL)
                        .session(sessao).with(csrf()))
                .andExpect(status().isBadRequest());

        assertSenhaOriginal(login);
    }

    @Test
    void deveBloquearAlteracaoSemCsrf() throws Exception {

        String login = cadastrarUsuario(PerfilUsuario.ADMIN);
        MockHttpSession sessao = autenticar(login);

        mockMvc.perform(requisicao(SENHA_ATUAL, NOVA_SENHA, NOVA_SENHA)
                        .session(sessao))
                .andExpect(status().isForbidden());

        assertSenhaOriginal(login);
    }

    @Test
    void deveBloquearAlteracaoSemAutenticacao() throws Exception {

        mockMvc.perform(requisicao(SENHA_ATUAL, NOVA_SENHA, NOVA_SENHA)
                        .with(csrf())
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    private String cadastrarUsuario(PerfilUsuario perfil) {
        String login = "senha.teste." + UUID.randomUUID();
        usuarioService.cadastrar(login, SENHA_ATUAL, perfil);
        return login;
    }

    private MockHttpSession autenticar(String login) throws Exception {
        return (MockHttpSession) mockMvc.perform(
                        formLogin().user(login).password(SENHA_ATUAL))
                .andExpect(authenticated().withUsername(login))
                .andReturn().getRequest().getSession(false);
    }

    private void assertSenhaOriginal(String login) {
        assertTrue(passwordEncoder.matches(SENHA_ATUAL,
                usuarioService.loadUserByUsername(login).getPassword()));
    }

    private MockHttpServletRequestBuilder requisicao(
            String atual, String nova, String confirmacao) {
        return patch("/sessao/senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "senhaAtual": "%s",
                            "novaSenha": "%s",
                            "confirmacaoNovaSenha": "%s"
                        }
                        """.formatted(atual, nova, confirmacao));
    }
}
