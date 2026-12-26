package br.com.vitordiego.pedidos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI configurarOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Pedidos e Estoque")
                        .version("0.0.1")
                        .description(
                                "API REST para gerenciamento de produtos, " +
                                        "categorias, clientes, estoque, pedidos, " +
                                        "pagamentos e relatórios."
                        ));
    }
}