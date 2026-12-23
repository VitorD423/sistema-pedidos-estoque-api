package br.com.vitordiego.pedidos.cliente;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "cliente_seq"
    )
    @SequenceGenerator(
            name = "cliente_seq",
            sequenceName = "cliente_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "nome_completo", nullable = false)
    private String nomeCompleto;

    @Column(nullable = false, unique = true,
            length = 11, updatable = false)
    private String cpf;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String telefone;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "cliente_enderecos",
            joinColumns = @JoinColumn(name = "cliente_id")
    )
    @OrderColumn(name = "ordem")
    private List<Endereco> enderecos = new ArrayList<>();

    protected Cliente() {
    }

    public Cliente(String nomeCompleto, String cpf,
                   String email, String telefone) {

        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome completo é obrigatório");
        }

        if (!ValidadorCpf.validar(cpf)) {
            throw new IllegalArgumentException("CPF inválido");
        }

        if (email == null ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("E-mail inválido");
        }

        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException(
                    "Telefone é obrigatório");
        }

        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf.replaceAll("\\D", "");
        this.email = email;
        this.telefone = telefone;
    }

    public void adicionarEndereco(Endereco endereco) {

        if (endereco == null) {
            throw new IllegalArgumentException(
                    "Endereço é obrigatório");
        }

        enderecos.add(endereco);
    }

    public void removerEndereco(Endereco endereco) {

        if (!enderecos.remove(endereco)) {
            throw new IllegalStateException(
                    "Endereço não encontrado");
        }
    }

    public List<Endereco> getEnderecos() {
        return List.copyOf(enderecos);
    }

    public void alterarNome(String novoNome) {

        if (novoNome == null || novoNome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome completo é obrigatório");
        }

        this.nomeCompleto = novoNome;
    }

    public void alterarEmail(String novoEmail) {

        if (novoEmail == null ||
                !novoEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("E-mail inválido");
        }

        this.email = novoEmail;
    }

    public void alterarTelefone(String novoTelefone) {

        if (novoTelefone == null || novoTelefone.isBlank()) {
            throw new IllegalArgumentException(
                    "Telefone é obrigatório");
        }

        this.telefone = novoTelefone;
    }

    public Long getId() {
        return id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "id=" + id +
                '}';
    }

    public void removerEndereco(int indice) {

        if (indice < 0 || indice >= enderecos.size()) {
            throw new IllegalArgumentException(
                    "Posição do endereço inválida");
        }

        enderecos.remove(indice);
    }
}