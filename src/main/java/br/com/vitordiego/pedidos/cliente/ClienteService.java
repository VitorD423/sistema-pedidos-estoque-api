package br.com.vitordiego.pedidos.cliente;

import br.com.vitordiego.pedidos.excecao.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente cadastrarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente é obrigatório");
        }

        if (cliente.getId() != null) {
            throw new IllegalStateException(
                    "Cliente já cadastrado");
        }

        if (clienteRepository.existsByCpf(cliente.getCpf())) {
            throw new IllegalStateException(
                    "CPF já cadastrado");
        }

        return clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "ID é obrigatório");
        }

        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente não encontrado"));
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorCpf(String cpf) {

        if (!ValidadorCpf.validar(cpf)) {
            throw new IllegalArgumentException("CPF inválido");
        }

        String cpfNormalizado = cpf.replaceAll("\\D", "");

        return clienteRepository.findByCpf(cpfNormalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarPorNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome é obrigatório");
        }

        return clienteRepository
                .findByNomeCompletoContainingIgnoreCase(nome);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarClientes() {

        return clienteRepository.findAll();
    }

    public ClienteResponse cadastrar(ClienteRequest request) {

        Cliente cliente = new Cliente(
                request.nomeCompleto(),
                request.cpf(),
                request.email(),
                request.telefone()
        );

        return ClienteResponse.de(cadastrarCliente(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {

        return listarClientes()
                .stream()
                .map(ClienteResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse consultarPorId(Long id) {

        return ClienteResponse.de(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> consultarPorNome(String nome) {

        return buscarPorNome(nome)
                .stream()
                .map(ClienteResponse::de)
                .toList();
    }

    public ClienteResponse adicionarEndereco(
            Long id, EnderecoRequest request) {

        Cliente cliente = buscarPorId(id);

        Endereco endereco = new Endereco(
                request.cep(),
                request.rua(),
                request.numero(),
                request.complemento(),
                request.bairro(),
                request.cidade(),
                request.estado()
        );

        cliente.adicionarEndereco(endereco);

        return ClienteResponse.de(cliente);
    }

    public ClienteResponse atualizarDados(
            Long id, ClienteAtualizacaoRequest request) {

        Cliente cliente = buscarPorId(id);

        cliente.alterarNome(request.nomeCompleto());
        cliente.alterarEmail(request.email());
        cliente.alterarTelefone(request.telefone());

        return ClienteResponse.de(cliente);
    }

    public ClienteResponse removerEndereco(
            Long id, int indice) {

        Cliente cliente = buscarPorId(id);

        cliente.removerEndereco(indice);

        return ClienteResponse.de(cliente);
    }
}