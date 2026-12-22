package br.com.vitordiego.pedidos.cliente;

    public class ClienteServiceTest {

        public static void main(String[] args) {

            ClienteService service = new ClienteService();

            Cliente joao = new Cliente(
                    "João Silva",
                    "529.982.247-25",
                    "joao@example.com",
                    "81999999999"
            );

            Cliente maria = new Cliente(
                    "Maria Santos",
                    "123.456.789-09",
                    "maria@example.com",
                    "81988888888"
            );

            service.cadastrarCliente(joao);
            service.cadastrarCliente(maria);

            System.out.println("BUSCA POR ID");
            System.out.println(service.buscarPorId(joao.getId())
                    .getNomeCompleto());

            System.out.println("\nBUSCA POR CPF");
            System.out.println(service.buscarPorCpf("52998224725")
                    .getNomeCompleto());

            System.out.println("\nBUSCA POR NOME");
            service.buscarPorNome("maria")
                    .forEach(cliente ->
                            System.out.println(cliente.getNomeCompleto()));

            System.out.println("\nTODOS OS CLIENTES");
            service.listarClientes()
                    .forEach(cliente ->
                            System.out.println(cliente.getNomeCompleto()));

            System.out.println("\nTESTE DE CPF DUPLICADO");

            try {
                Cliente duplicado = new Cliente(
                        "Outro Cliente",
                        "52998224725",
                        "teste@example.com",
                        "81977777777"
                );

                service.cadastrarCliente(duplicado);

            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            System.out.println("\nTESTE DE ID INEXISTENTE");

            try {
                service.buscarPorId(999L);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }

            System.out.println("\nTotal de clientes: "
                    + service.listarClientes().size());
        }
    }
