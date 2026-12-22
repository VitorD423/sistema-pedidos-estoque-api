package br.com.vitordiego.pedidos.cliente;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class ClienteService {

    private final Map<Long, Cliente> clientes = new HashMap<>();

    public void cadastrarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }

        if (clientes.containsKey(cliente.getId())) {
            throw new IllegalStateException("Cliente já cadastrado");
        }

        for (Cliente cadastrado : clientes.values()) {
            if (cadastrado.getCpf().equals(cliente.getCpf())) {
                throw new IllegalStateException("CPF já cadastrado");
            }
        }

        clientes.put(cliente.getId(), cliente);
    }

    public Cliente buscarPorId(Long id) {

        if (id == null) {
            throw new IllegalArgumentException("ID é obrigatório");
        }

        Cliente cliente = clientes.get(id);

        if (cliente == null) {
            throw new IllegalStateException("Cliente não encontrado");
        }

        return cliente;
    }

    public Cliente buscarPorCpf(String cpf) {

        if (!ValidadorCpf.validar(cpf)) {
            throw new IllegalArgumentException("CPF inválido");
        }

        String cpfNormalizado = cpf.replaceAll("\\D", "");

        for (Cliente cliente : clientes.values()) {
            if (cliente.getCpf().equals(cpfNormalizado)) {
                return cliente;
            }
        }

        throw new IllegalStateException("Cliente não encontrado");
    }

    public List<Cliente> buscarPorNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }

        return clientes.values()
                .stream()
                .filter(cliente -> cliente.getNomeCompleto()
                        .toLowerCase(Locale.ROOT)
                        .contains(nome.toLowerCase(Locale.ROOT)))
                .toList();
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes.values());
    }
}