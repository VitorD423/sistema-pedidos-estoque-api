package br.com.vitordiego.pedidos.cliente;

import java.util.List;

public record ClienteResponse(
        Long id,
        String nomeCompleto,
        String email,
        String telefone,
        List<EnderecoResponse> enderecos
) {

    public static ClienteResponse de(Cliente cliente) {

        return new ClienteResponse(
                cliente.getId(),
                cliente.getNomeCompleto(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getEnderecos()
                        .stream()
                        .map(EnderecoResponse::de)
                        .toList()
        );
    }

    public record EnderecoResponse(
            String cep,
            String rua,
            String numero,
            String complemento,
            String bairro,
            String cidade,
            String estado
    ) {

        public static EnderecoResponse de(Endereco endereco) {

            return new EnderecoResponse(
                    endereco.getCep(),
                    endereco.getRua(),
                    endereco.getNumero(),
                    endereco.getComplemento(),
                    endereco.getBairro(),
                    endereco.getCidade(),
                    endereco.getEstado()
            );
        }
    }
}