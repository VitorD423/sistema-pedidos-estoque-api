package br.com.vitordiego.pedidos.cliente;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorCpfTest {

    @Test
    void deveAceitarCpfValido() {

        assertTrue(ValidadorCpf.validar("52998224725"));
    }

    @Test
    void deveAceitarCpfComPontuacao() {

        assertTrue(ValidadorCpf.validar("529.982.247-25"));
    }

    @Test
    void naoDeveAceitarCpfNulo() {

        assertFalse(ValidadorCpf.validar(null));
    }

    @Test
    void naoDeveAceitarCpfVazio() {

        assertFalse(ValidadorCpf.validar(""));
    }

    @Test
    void naoDeveAceitarCpfComMenosDigitos() {

        assertFalse(ValidadorCpf.validar("123456789"));
    }

    @Test
    void naoDeveAceitarCpfComMaisDigitos() {

        assertFalse(ValidadorCpf.validar("529982247250"));
    }

    @Test
    void naoDeveAceitarCpfComDigitosIguais() {

        assertFalse(ValidadorCpf.validar("11111111111"));
    }

    @Test
    void naoDeveAceitarCpfComDigitoVerificadorInvalido() {

        assertFalse(ValidadorCpf.validar("52998224726"));
    }
}