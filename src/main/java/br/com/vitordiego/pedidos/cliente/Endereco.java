package br.com.vitordiego.pedidos.cliente;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.Locale;

@Embeddable
public class Endereco {

    @Column(nullable = false, length = 8)
    private String cep;

    @Column(nullable = false)
    private String rua;

    @Column(nullable = false)
    private String numero;

    private String complemento;

    @Column(nullable = false)
    private String bairro;

    @Column(nullable = false)
    private String cidade;

    @Column(nullable = false, length = 2)
    private String estado;

    protected Endereco() {
    }

    public Endereco(String cep, String rua, String numero,
                    String complemento, String bairro,
                    String cidade, String estado) {

        if (cep == null || !cep.matches("\\d{5}-?\\d{3}")) {
            throw new IllegalArgumentException("CEP inválido");
        }

        if (rua == null || rua.isBlank()) {
            throw new IllegalArgumentException("Rua é obrigatória");
        }

        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Número é obrigatório");
        }

        if (bairro == null || bairro.isBlank()) {
            throw new IllegalArgumentException("Bairro é obrigatório");
        }

        if (cidade == null || cidade.isBlank()) {
            throw new IllegalArgumentException("Cidade é obrigatória");
        }

        if (estado == null || !estado.matches("[a-zA-Z]{2}")) {
            throw new IllegalArgumentException("Sigla do estado inválida");
        }

        this.cep = cep.replace("-", "");
        this.rua = rua;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado.toUpperCase(Locale.ROOT);
    }

    public String getCep() {
        return cep;
    }

    public String getRua() {
        return rua;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Endereco outro)) {
            return false;
        }

        return Objects.equals(cep, outro.cep)
                && Objects.equals(rua, outro.rua)
                && Objects.equals(numero, outro.numero)
                && Objects.equals(complemento, outro.complemento)
                && Objects.equals(bairro, outro.bairro)
                && Objects.equals(cidade, outro.cidade)
                && Objects.equals(estado, outro.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cep, rua, numero, complemento,
                bairro, cidade, estado);
    }

    @Override
    public String toString() {
        return "Endereco{" +
                "cep='" + cep + '\'' +
                ", rua='" + rua + '\'' +
                ", numero='" + numero + '\'' +
                ", complemento='" + complemento + '\'' +
                ", bairro='" + bairro + '\'' +
                ", cidade='" + cidade + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}