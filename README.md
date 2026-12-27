# Pedidos & Estoque — API Java

API REST em **Java 17, Spring Boot e Oracle** que coordena pedidos, pagamentos simulados e estoque. Quando um cliente inclui um produto no pedido, o sistema reserva as unidades e preserva o preço daquele momento. A aprovação do pagamento confirma a venda. Um reembolso cancela o pedido e devolve as unidades ao estoque.

A suíte de **116 testes** cobre regras de negócio e integração com Oracle. Entre os fluxos exercitados estão pedido e pagamento, permissões de administrador e operador e encerramento de sessões após a troca de senha.

[Veja o painel React em funcionamento na captura de tela](https://github.com/VitorD423/sistema-pedidos-estoque-web) · [Consulte os testes automatizados](#testes-automatizados)

## Tecnologias utilizadas

- Java 17
- Spring Boot 4.2.1
- Spring MVC
- Spring Data JPA
- Spring Security
- Hibernate
- Oracle Database
- Maven
- Swagger / OpenAPI
- JUnit 5
- Mockito
- MockMvc
- Git e GitHub

## Funcionalidades

### Produtos e categorias
- Cadastro e consulta de produtos e categorias.
- Geração automática de SKU.
- Controle de produtos ativos e inativos.
- Validação de preços e datas de validade.

### Clientes
- Cadastro e atualização de clientes.
- Validação de CPF.
- Gerenciamento de endereços.
- Consultas por nome e identificador.

### Estoque
- Controle de quantidade física, reservada e disponível.
- Registro de entradas de produtos.
- Reserva automática de estoque.
- Controle de estoque mínimo.
- Identificação de produtos que necessitam de reposição.

### Pedidos
- Criação de pedidos e gerenciamento de itens.
- Preservação do preço praticado no momento da compra.
- Reserva temporária de estoque.
- Finalização e cancelamento de pedidos.
- Cancelamento automático de pedidos expirados.

### Pagamentos
- Pagamentos simulados via PIX, cartão de crédito e débito.
- Aprovação e recusa de pagamentos.
- Reembolso de pagamentos aprovados.
- Atualização do estoque conforme o status do pedido.

### Relatórios
- Total de vendas.
- Quantidade de pedidos por status.
- Vendas agrupadas por SKU.
- Produtos que necessitam de reposição.

## Segurança

A aplicação utiliza Spring Security com autenticação baseada em sessão e controle de acesso por perfil.

| Perfil | Permissões |
|---|---|
| ADMIN | Administração do sistema, cadastro de usuários, gerenciamento de produtos, estoque e relatórios. |
| OPERADOR | Consultas e operações relacionadas a clientes, pedidos e pagamentos, respeitando as restrições de acesso. |

Recursos implementados:

- Autenticação de usuários.
- Autorização baseada em perfis.
- Armazenamento de senhas com hash BCrypt.
- Proteção contra CSRF.
- Bloqueio de requisições não autorizadas.
- Cadastro de operadores restrito a administradores.
- Alteração da própria senha por ADMIN ou OPERADOR em `PATCH /sessao/senha`, com senha atual, nova senha e confirmação (`senhaAtual`, `novaSenha`, `confirmacaoNovaSenha`).
- Encerramento da sessão atual e expiração das demais sessões registradas do usuário após a troca de senha.
- Credenciais configuradas por variáveis de ambiente.

## Arquitetura

O projeto utiliza arquitetura em camadas, com organização de pacotes por domínio.

```text
src/
├── main/
│   ├── java/br/com/vitordiego/pedidos/
│   │   ├── categoria/
│   │   ├── cliente/
│   │   ├── config/
│   │   ├── estoque/
│   │   ├── excecao/
│   │   ├── pagamento/
│   │   ├── pedido/
│   │   ├── produto/
│   │   ├── relatorio/
│   │   └── usuario/
│   └── resources/
└── test/
    ├── java/
    └── resources/
```

Responsabilidades das principais camadas:

- Controller: recebimento de requisições HTTP.
- Service: processamento das regras de negócio.
- Repository: acesso ao banco de dados.
- Entity: representação das entidades do domínio.
- DTO: transferência de dados entre a API e seus consumidores.

## Regras de negócio

- Produtos inativos não podem ser utilizados em novas vendas.
- Pedidos não podem reservar quantidades superiores ao estoque disponível.
- Reservas de estoque possuem prazo de 15 minutos.
- Pagamentos aprovados confirmam pedidos e efetuam a baixa de estoque.
- Cancelamentos liberam reservas de estoque.
- Reembolsos restauram o estoque correspondente.
- Operações utilizam transações e mecanismos de controle de concorrência.

## Principais endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /produtos | Listar produtos |
| POST | /produtos | Cadastrar produto |
| GET | /categorias | Listar categorias |
| POST | /categorias | Cadastrar categoria |
| GET | /clientes | Listar clientes |
| POST | /clientes | Cadastrar cliente |
| GET | /estoques | Consultar estoque |
| POST | /pedidos | Criar pedido |
| GET | /pedidos | Listar pedidos |
| PATCH | /pedidos/{id}/finalizar | Finalizar pedido |
| PATCH | /pedidos/{id}/cancelar | Cancelar pedido |
| POST | /pagamentos | Criar pagamento |
| PATCH | /pagamentos/{id}/aprovar | Aprovar pagamento |
| PATCH | /pagamentos/{id}/reembolsar | Reembolsar pagamento |
| GET | /relatorios/vendas/total | Consultar total de vendas |
| POST | /usuarios | Cadastrar operador |

A documentação completa dos endpoints está disponível no Swagger.

## Testes automatizados

O projeto possui 116 testes automatizados aprovados.

| Tipo | Quantidade |
|---|-----------:|
| Testes unitários |         89 |
| Testes de integração |         27 |
| Total |        116 |
| Falhas |          0 |
| Erros |          0 |

Os testes abrangem:

- Validação das entidades.
- Regras de negócio dos serviços.
- Integração com Oracle Database.
- Fluxo de pedidos, pagamentos e estoque.
- Autenticação e autorização.
- Proteção CSRF.
- Alteração de senha e expiração das sessões anteriores.

Os testes de integração utilizam um usuário de banco de dados separado, evitando interferência nos dados utilizados pela aplicação.

## Como executar o projeto

### Pré-requisitos

- JDK 17.
- Oracle Database Free em execução.
- Git.
- Conexão com o serviço FREEPDB1.

O Maven Wrapper está incluído no projeto.

### 1. Clonar o repositório

```bash
git clone https://github.com/VitorD423/sistema-pedidos-estoque-api.git
cd sistema-pedidos-estoque-api
```

### 2. Configurar o banco de dados

A configuração local utiliza:

```text
Host: localhost
Porta: 1521
Service Name: FREEPDB1
Usuário da aplicação: PEDIDOS_APP
Usuário de testes: PEDIDOS_TEST
```

Crie os usuários separadamente no Oracle, com permissões para conexão, criação de tabelas e sequences, além de quota no tablespace utilizado.

### 3. Configurar as variáveis de ambiente

No PowerShell:

```powershell
$senha = Read-Host "Senha do banco de dados" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password

$senha = Read-Host "Senha inicial do administrador" -AsSecureString
$env:APP_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password
```

A senha inicial do administrador deve atender às validações da aplicação, incluindo o mínimo de 12 caracteres.

A variável APP_ADMIN_PASSWORD é utilizada na criação inicial do administrador, quando ele ainda não existe.

### 4. Executar a aplicação

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Acessar o Swagger

Após iniciar a aplicação, acesse:

http://localhost:8080/swagger-ui.html

Utilize as credenciais do usuário cadastrado para realizar a autenticação.

### 6. Executar os testes

Configure a senha do usuário PEDIDOS_TEST:

```powershell
$senha = Read-Host "Senha do PEDIDOS_TEST" -AsSecureString
$env:DB_TEST_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password
```

Execute:

```powershell
.\mvnw.cmd test
```

Resultado da validação dos testes:

```text
Tests run: 116, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Status do projeto

Primeira versão do back-end concluída e validada por testes automatizados.

Projeto desenvolvido para fins educacionais e composição de portfólio profissional. Os pagamentos são simulados e a aplicação foi configurada para execução local, não constituindo uma solução pronta para produção.

## Autor

**Vitor Diego**

Estudante de Análise e Desenvolvimento de Sistemas, com foco em desenvolvimento back-end Java.

GitHub: https://github.com/VitorD423
