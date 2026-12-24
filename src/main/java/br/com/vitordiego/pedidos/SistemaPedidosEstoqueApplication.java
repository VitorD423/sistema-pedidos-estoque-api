package br.com.vitordiego.pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SistemaPedidosEstoqueApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SistemaPedidosEstoqueApplication.class, args);
    }
}