package br.com.vitordiego.pedidos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SistemaPedidosEstoqueApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {

        String usuario = jdbcTemplate.queryForObject(
                "SELECT USER FROM dual",
                String.class
        );

        Assertions.assertEquals("PEDIDOS_TEST", usuario);
    }
}