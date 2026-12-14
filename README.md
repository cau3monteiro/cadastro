# Cadastro e empréstimo de livros

API REST simples para cadastrar usuários e livros e controlar empréstimos, devoluções e multas.

## Requisitos

- Java 25
- Maven (ou o Maven Wrapper incluído no projeto)

## Como executar

Na pasta do projeto, configure as credenciais administrativas e execute:

```bash
APP_USERNAME=admin APP_PASSWORD='admin123' ./mvnw spring-boot:run
```

No PowerShell, configure as credenciais e inicie com:

```powershell
$env:APP_USERNAME = "admin"
$env:APP_PASSWORD = "admin123"
.\mvnw.cmd spring-boot:run
```

A API inicia, por padrão, em `http://localhost:8080`.

## Interface web

Ao iniciar a aplicação, a interface estática fica disponível em `http://localhost:8080/`.
O painel exige autenticação administrativa por sessão. Defina `APP_USERNAME` e
`APP_PASSWORD` no ambiente antes de iniciar; não há credenciais padrão. A senha
deve ter entre 14 e 128 caracteres e é codificada com BCrypt em memória, sem ser
salva no banco. A aplicação não inicia se as credenciais estiverem ausentes ou
a senha não cumprir esse tamanho. Use uma senha única e não compartilhe-a. Use o botão **Sair**
para invalidar a sessão. O formulário de acesso fica em `/login.html`.

As requisições de escrita também exigem proteção CSRF. A interface obtém o token
automaticamente e o envia em cada operação que altera dados.
Em produção, publique somente atrás de HTTPS e defina
`SESSION_COOKIE_SECURE=true`; a configuração local mantém esse atributo desligado
para permitir desenvolvimento em `localhost` sem TLS.
O endpoint `GET /biblioteca/resumo` fornece contagens de usuários e livros ativos,
empréstimos ativos e empréstimos atrasados. O painel inicial usa esse resumo,
com atalhos para os fluxos de empréstimos, acervo e multas. A interface também apresenta
seções para usuários, livros e exemplares, empréstimos e multas.

A seção de usuários permite cadastrar, listar, editar, desativar e reativar usuários.
A seção de livros e exemplares permite cadastrar livros e exemplares, consultar itens
ativos e inativos e ativar ou desativar seus registros. A seção de empréstimos permite
registrar empréstimos, acompanhar e devolver empréstimos ativos, renovar empréstimos
na data prevista e consultar o histórico com filtros por usuário e situação. A seção
de multas permite consultar empréstimos atrasados, saldos pendentes e pagamentos,
além de registrar pagamentos parciais.

Para executar os testes:

```bash
./mvnw test
```

Os testes de concorrência de empréstimos e pagamentos de multas usam PostgreSQL
via Testcontainers e precisam do Docker em execução. Sem Docker, esses testes são
ignorados; os demais continuam usando o H2 em memória.
O workflow do GitHub Actions executa `./mvnw test` em um runner com Docker para
incluir também os testes PostgreSQL e falha caso esses testes sejam ignorados.

## Como a lógica funciona

- **Usuários** são cadastrados com nome, e-mail e CPF.
- **Livros** são cadastrados pelo nome e podem ter vários exemplares. Um livro está disponível quando possui ao menos um exemplar ativo que não está emprestado.
- **Empréstimos** relacionam um exemplar a um usuário e guardam as datas do empréstimo, da devolução prevista e da devolução efetiva.
- Ao emprestar, o sistema verifica se o exemplar, o livro e o usuário estão ativos e impede um novo empréstimo do mesmo exemplar enquanto ele já estiver emprestado.
- Um livro não pode ser desativado enquanto possuir empréstimos ativos; primeiro é necessário registrar a devolução.
- O prazo padrão é de **7 dias**. Depois do prazo, a multa calculada é de **R$ 2,00 por dia de atraso**.
- A devolução é feita pelo ID do empréstimo. Empréstimos têm situação (`ATIVO`, `DEVOLVIDO` ou `RENOVADO`); apenas os ativos podem ser devolvidos ou renovados.
- A renovação deve ser feita no dia previsto para a devolução. Ela encerra o empréstimo atual e cria um novo empréstimo com prazo de 7 dias.
- Pagamentos de multa são registrados por empréstimo. O saldo corresponde à multa calculada menos os pagamentos já registrados; pagamentos parciais são aceitos.
- Usuários, livros e exemplares podem ser desativados e reativados. Um livro com qualquer empréstimo no histórico não pode ser excluído. Desativar um usuário não apaga seus empréstimos; um empréstimo ativo ainda pode ser devolvido.

## Endpoints

Todos os endpoints usam JSON, exceto os parâmetros indicados na URL.

### Usuários

| Método | Caminho | Ação |
|---|---|---|
| `GET` | `/usuarios` | Lista usuários |
| `GET` | `/usuarios/inativos` | Lista usuários desativados |
| `GET` | `/usuarios/pagina?ativo=true&page=0&size=20&q=ana` | Lista usuários ativos ou inativos com paginação e busca opcional por nome ou e-mail |
| `GET` | `/usuarios/{id}` | Busca um usuário |
| `POST` | `/usuarios` | Cadastra um usuário |
| `PUT` | `/usuarios/{id}` | Atualiza nome, e-mail e CPF |
| `DELETE` | `/usuarios/{id}` | Desativa um usuário |
| `PATCH` | `/usuarios/{id}/ativacao` | Reativa um usuário |
| `GET` | `/usuarios/{usuarioId}/multas/saldo-pendente` | Consulta o saldo de multas pendentes do usuário |
| `GET` | `/usuarios/{usuarioId}/multas/resumo` | Consulta o saldo total e os saldos pendentes por empréstimo |
| `GET` | `/usuarios/{usuarioId}/pagamentos` | Lista pagamentos de multa do usuário |
| `GET` | `/usuarios/{usuarioId}/pagamentos/pagina?page=0&size=20` | Lista pagamentos de multa do usuário de forma paginada por data e ID; tamanho máximo: 100 |

O CPF é recebido no cadastro e na atualização, mas não é incluído nas respostas
JSON. Ao editar pela interface, informe o CPF novamente.

Exemplo de cadastro:

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "cpf": "12345678900"
}
```

### Livros

| Método | Caminho | Ação |
|---|---|---|
| `GET` | `/livros` | Lista livros ativos |
| `GET` | `/livros/disponiveis` | Lista livros com exemplar disponível |
| `GET` | `/livros/inativos` | Lista livros desativados |
| `GET` | `/livros/pagina?ativo=true&page=0&size=20&q=Hobbit` | Lista livros ativos ou inativos de forma paginada; `q` faz busca opcional por nome e tamanho máximo: 100 |
| `POST` | `/livros` | Cadastra um livro |
| `PATCH` | `/livros/{livroId}/desativacao` | Desativa um livro |
| `PATCH` | `/livros/{livroId}/ativacao` | Reativa um livro |
| `DELETE` | `/livros/{livroId}` | Exclui um livro sem histórico de empréstimos |

Exemplo de cadastro:

```json
{
  "nome": "O Hobbit"
}
```

### Exemplares

| Método | Caminho | Ação |
|---|---|---|
| `POST` | `/livros/{livroId}/exemplares?codigoPatrimonio={codigo}` | Cadastra um exemplar para o livro |
| `GET` | `/livros/{livroId}/exemplares/ativos` | Lista exemplares ativos |
| `GET` | `/livros/{livroId}/exemplares/ativos/pagina?page=0&size=20&q=EX-` | Lista exemplares ativos do livro de forma paginada; `q` busca opcional por código patrimonial |
| `GET` | `/livros/{livroId}/exemplares/inativos` | Lista exemplares desativados |
| `GET` | `/livros/{livroId}/exemplares/resumo/pagina?page=0&size=20&q=EX-` | Lista exemplares ativos paginados com disponibilidade; `q` faz busca opcional por código patrimonial |
| `GET` | `/livros/{livroId}/exemplares/inativos/pagina?page=0&size=20&q=EX-` | Lista exemplares inativos paginados; `q` faz busca opcional por código patrimonial |
| `GET` | `/livros/{livroId}/exemplares/disponiveis` | Lista exemplares disponíveis para empréstimo |
| `GET` | `/livros/{livroId}/exemplares/disponiveis/pagina?page=0&size=20&q=EX-` | Lista exemplares disponíveis do livro de forma paginada; aceita busca opcional por título ou patrimônio |
| `GET` | `/livros/exemplares/disponiveis` | Lista em lote os exemplares disponíveis de todos os livros ativos |
| `GET` | `/livros/exemplares/disponiveis/pagina?page=0&size=20&q=Hobbit` | Lista em lote os exemplares disponíveis de forma paginada; `q` busca por título do livro ou código patrimonial; tamanho máximo: 100 |
| `GET` | `/livros/{livroId}/exemplares/resumo` | Lista exemplares ativos com indicador de disponibilidade |
| `PATCH` | `/livros/{livroId}/exemplares/{exemplarId}/desativacao` | Desativa um exemplar que não esteja emprestado |
| `PATCH` | `/livros/{livroId}/exemplares/{exemplarId}/ativacao` | Reativa um exemplar |

### Empréstimos

| Método | Caminho | Ação |
|---|---|---|
| `GET` | `/emprestimos` | Lista todos os empréstimos |
| `GET` | `/emprestimos/pagina?page=0&size=20&usuarioId=1&situacao=ATIVO&q=termo&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista todos os empréstimos de forma paginada; aceita os mesmos filtros do histórico e tamanho máximo de 100 |
| `GET` | `/emprestimos/historico?page=0&size=20&q=termo&usuarioId=1&situacao=ATIVO&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista o histórico paginado, ordenado do mais recente para o mais antigo; aceita busca opcional por usuário, livro ou patrimônio e filtros `usuarioId`, `situacao`, `dataInicio` e `dataFim` (tamanho máximo: 100) |
| `GET` | `/emprestimos/ativos` | Lista empréstimos ativos |
| `GET` | `/emprestimos/ativos/pagina?page=0&size=20&q=termo&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista empréstimos ativos paginados, do mais recente para o mais antigo; aceita busca por usuário, livro ou patrimônio e período inclusivo da data do empréstimo (tamanho máximo: 100) |
| `GET` | `/emprestimos/atrasados` | Lista empréstimos ativos em atraso |
| `GET` | `/emprestimos/atrasados/pagina?page=0&size=20&q=termo&dataPrevistaInicio=2026-01-01&dataPrevistaFim=2026-01-31` | Lista empréstimos atrasados paginados por data prevista e ID; aceita busca por usuário, livro ou patrimônio e período inclusivo da devolução prevista; tamanho máximo: 100 |
| `GET` | `/emprestimos/usuario/{usuarioId}` | Lista empréstimos de um usuário |
| `GET` | `/emprestimos/usuario/{usuarioId}/pagina?page=0&size=20&q=termo&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista empréstimos de um usuário paginados do mais recente para o mais antigo; aceita busca por livro ou patrimônio e período inclusivo da data do empréstimo (tamanho máximo: 100) |
| `GET` | `/emprestimos/usuario/{usuarioId}/atrasados` | Lista empréstimos em atraso de um usuário |
| `GET` | `/emprestimos/usuario/{usuarioId}/atrasados/pagina?page=0&size=20&q=termo&dataPrevistaInicio=2026-01-01&dataPrevistaFim=2026-01-31` | Lista empréstimos em atraso de um usuário paginados por data prevista e ID; aceita busca por livro ou patrimônio e período inclusivo da devolução prevista (tamanho máximo: 100) |
| `GET` | `/emprestimos/usuario/{usuarioId}/multa-total` | Consulta a multa total calculada para os empréstimos do usuário |
| `POST` | `/emprestimos?exemplarId={exemplarId}&usuarioId={usuarioId}` | Empresta um exemplar |
| `POST` | `/emprestimos/{emprestimoId}/devolucao` | Registra a devolução |
| `POST` | `/emprestimos/{emprestimoId}/renovacao` | Renova um empréstimo na data prevista para devolução |

A criação do empréstimo recebe o ID do exemplar e o ID do usuário como parâmetros de consulta, por exemplo:

```text
POST http://localhost:8080/emprestimos?exemplarId=1&usuarioId=1
```

### Pagamentos de multa

Os pagamentos são associados a um empréstimo. A data deve ser enviada no formato ISO `AAAA-MM-DD`, e `valorPago` deve ser um valor positivo que não ultrapasse o saldo atual da multa.

| Método | Caminho | Ação |
|---|---|---|
| `GET` | `/emprestimos/{emprestimoId}/pagamentos` | Lista pagamentos do empréstimo, ordenados por data |
| `GET` | `/emprestimos/{emprestimoId}/pagamentos/pagina?page=0&size=20&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista pagamentos do empréstimo de forma paginada por data e ID; aceita período inclusivo pelas datas; tamanho máximo: 100 |
| `GET` | `/emprestimos/{emprestimoId}/pagamentos/saldo` | Consulta o saldo da multa do empréstimo |
| `POST` | `/emprestimos/{emprestimoId}/pagamentos?valorPago={valor}&dataDePagamento={data}` | Registra um pagamento de multa |
| `GET` | `/usuarios/{usuarioId}/pagamentos/historico?page=0&size=20&q=O%20Hobbit&dataInicio=2026-01-01&dataFim=2026-01-31` | Lista pagamentos do usuário paginados por data e ID; aceita busca por título ou patrimônio e período inclusivo pelas datas (tamanho máximo: 100) |

Os resumos paginados de pagamentos incluem `livroNome` e `codigoPatrimonio`
para identificar o empréstimo associado sem uma consulta adicional.

Exemplo de pagamento de R$ 5,00:

```text
POST http://localhost:8080/emprestimos/1/pagamentos?valorPago=5.00&dataDePagamento=2026-10-29
```

O cadastro retorna `201 Created`. O pagamento não pode ter valor nulo ou não positivo, exceder o saldo da multa ou ter data futura. Empréstimo inexistente retorna `404`; dados inválidos retornam `400`.

## Estrutura do projeto

- `controller`: recebe as requisições HTTP e define os caminhos da API.
- `service`: concentra as regras de empréstimo, renovação, devolução, cálculo de multa e pagamentos.
- `repository`: consulta e grava dados usando Spring Data JPA.
- `entities`: define as entidades persistidas, incluindo usuários, livros, exemplares, empréstimos e pagamentos de multa.

## Banco de dados

O projeto usa H2 em memória por padrão. Os dados são perdidos quando a aplicação
é encerrada. O console do H2 fica desabilitado por padrão. Para habilitá-lo
somente em um ambiente local de desenvolvimento, inicie a aplicação com:

```bash
SPRING_H2_CONSOLE_ENABLED=true ./mvnw spring-boot:run
```

Nesse modo, o console fica disponível em `http://localhost:8080/h2-console`,
com JDBC URL `jdbc:h2:mem:cadastro`, usuário `sa` e senha vazia. Não habilite o
console em ambientes acessíveis por outras pessoas ou em produção.

Para persistir os dados em PostgreSQL, use o perfil `postgres`. Crie previamente
um banco e um usuário no PostgreSQL e informe as credenciais por variáveis de
ambiente; não há credenciais padrão no projeto:

```bash
SPRING_PROFILES_ACTIVE=postgres \
DB_USERNAME=cadastro \
DB_PASSWORD='sua-senha' \
./mvnw spring-boot:run
```

Por padrão, o perfil conecta a `localhost:5432/cadastro`. É possível configurar
`DB_HOST`, `DB_PORT` e `DB_NAME`, ou substituir a URL completa com `DB_URL`.
Ao iniciar, Flyway cria/atualiza o esquema pelas migrações existentes e o
Hibernate valida as entidades. Os dados que estavam no H2 não são transferidos
automaticamente para o PostgreSQL.

O esquema é criado e versionado pelo Flyway em `src/main/resources/db/migration`.
Para alterar o banco, adicione uma nova migração versionada (por exemplo,
`V2__descricao_da_alteracao.sql`); não edite uma migração que já tenha sido
aplicada. O Hibernate usa `ddl-auto=validate` para verificar se as entidades
correspondem ao esquema, sem modificá-lo automaticamente.

## Erros da API

O tratamento centralizado fica em `controller/ApiExceptHandler.java`. Em geral,
registros não encontrados retornam `404`, dados ou operações inválidas retornam
`400`, e conflitos de estado retornam `409`. Erros de requisição usam o formato
JSON `{"erro":"mensagem"}`, incluindo parâmetros obrigatórios ausentes, parâmetros
com tipo ou formato inválido, corpos JSON malformados, rotas inexistentes e métodos
HTTP ou tipos de conteúdo não suportados.
