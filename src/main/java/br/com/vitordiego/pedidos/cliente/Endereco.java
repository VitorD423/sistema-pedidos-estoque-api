package br.com.vitordiego.pedidos.cliente;

public class Endereco {
    private final String cep;
    private final String rua;
    private final String numero;
    private final String complemento;
    private final String bairro;
    private final String cidade;
    private final String estado;

    public Endereco(String cep, String rua, String numero, String complemento, String bairro, String cidade, String estado) {

        if (cep == null || !cep.matches("\\d{5}-?\\d{3}")){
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
        this.estado = estado.toUpperCase();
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
