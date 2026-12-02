---
sessionId: session-261130-110450-f3bf
---

# Diagnóstico e Prioridade

### Evidências observadas
- `UsuarioController.listar()` e `listarInativos()` entregam `List<Usuario>`; `UsuarioRepository.findByAtivoTrue()` e `findByAtivoFalse()` não recebem `Pageable`.
- Em `src/main/resources/static/js/app.js`, `carregarUsuarios()` e `carregarUsuariosInativos()` buscam a coleção completa; a interface então renderiza apenas três registros, oferecendo “Mostrar todos”. Isso faz a resposta e a memória do navegador crescerem mesmo quando poucos itens aparecem.
- Há um padrão existente de paginação em `EmprestimoController`, `PaginaEmprestimosResposta` e nos controles de empréstimos/pagamentos de `index.html` e `app.js`.
- A rota completa `/usuarios` também alimenta o seletor de usuários do formulário de empréstimos (`carregarEmprestimos()`). Substituí-la diretamente por uma página poderia deixar usuários fora das opções.
- A API não tem configuração de autenticação/autorização encontrada em `src/main`; como o uso informado é somente local, isso fica registrado como risco condicional antes de qualquer exposição em rede, não como foco desta rodada.

### Priorização
1. **Selecionada — paginação do diretório de usuários:** lacuna comprovada de eficiência, visível tanto para usuários ativos quanto inativos; há padrão arquitetural existente para seguir.
2. **Recomendação posterior — limitar outras coleções grandes:** livros, exemplares disponíveis e opções do formulário de empréstimos também usam coleções sem paginação em alguns fluxos; manter fora desta melhoria única.
3. **Risco condicional — controle de acesso:** tratar antes de disponibilizar a API em rede; não é necessário para o cenário local declarado.

Não encontrei, no fluxo de usuários examinado, evidência de uma regra de negócio central faltante. A prioridade escolhida é uma melhoria de desempenho/completude da consulta, não uma regra nova.

# Technical Design

### Resultado e limites
Paginar as listas de usuários ativos e inativos na interface, transferindo/renderizando apenas uma página por solicitação. Preservar `GET /usuarios` e `GET /usuarios/inativos` sem alteração para manter compatibilidade com o seletor de empréstimos e outros consumidores existentes. A busca paginada atende às telas de catálogo; não resolve nesta rodada o carregamento completo necessário ao seletor.

### Implementação alinhada ao projeto
- `UsuarioRepository`: adicionar consulta paginada por estado ativo, usando `Page<Usuario>` e `Pageable` do Spring Data; manter os métodos atuais usados pelas rotas existentes.
- `UsuarioService`: expor a consulta paginada sem mover regras de negócio para o controlador.
- `UsuarioController`: adicionar rota de leitura paginada, por exemplo `GET /usuarios/pagina?ativo=true&page=0&size=20`; validar página não negativa e tamanho entre 1 e 100 como em `EmprestimoController`.
- `dto`: criar resposta de página seguindo `PaginaEmprestimosResposta`/`PaginaPagamentosResposta`; usar um resumo do usuário com apenas os campos necessários à lista (`id`, `nome`, `email` e, se necessário, estado), sem CPF.
- `src/main/resources/static/index.html` e `app.js`: substituir “Mostrar todos” por controles anterior/próxima e indicador de página para listas ativas e inativas. Usar ordenação estável por `id` para que os registros não mudem de página entre requisições. Após ativar/desativar o último registro de uma página, voltar à última página ainda válida.
- Preservar os `fetch('/usuarios')` e `fetch('/usuarios/inativos')` existentes em outros fluxos; somente as listas administrativas passarão para a rota paginada.

### Fluxo
```mermaid
graph LR
    UI[Lista de usuários] -->|page, size, ativo| C[UsuarioController]
    C --> S[UsuarioService]
    S --> R[UsuarioRepository]
    R --> DB[(Banco de dados)]
    R --> S
    S --> C
    C -->|content e metadados| UI
    L[Seletor de empréstimo] -->|rota completa preservada| C
```

### Conceitos para acompanhar
- **Paginação no servidor:** o banco seleciona somente o intervalo solicitado, em vez de enviar toda a tabela para o navegador.
- **`Pageable` e `Page`:** `Pageable` descreve número/tamanho/ordenação; `Page` também informa total de itens e páginas.
- **Contrato compatível:** adicionar uma rota para a nova forma de consulta evita alterar inesperadamente consumidores da rota antiga.
- **DTO (objeto de transferência):** formato de resposta explícito; aqui limita os dados enviados e evita incluir CPF na listagem.
- **Ordenação estável:** ordenar por uma chave única, como `id`, evita saltos e repetições entre páginas.

### Riscos e dependências
O contrato paginado deve manter os nomes de metadados compatíveis com o padrão já usado pela interface (`content`, `number`, `totalPages`, `totalElements`, `first`, `last`). As rotas antigas continuam sem limite para preservar compatibilidade; portanto, esta mudança reduz a carga das telas do diretório, mas não elimina todas as leituras completas de usuários. O projeto não apresenta testes JavaScript existentes; evitar adicionar uma nova infraestrutura de testes de interface sem necessidade, e cobrir o contrato da API com os testes Spring já adotados.

# Testing

### Validação
Estender `UsuarioControllerTest` para verificar a resposta paginada, os metadados e a validação de parâmetros: página negativa, tamanho zero e tamanho acima de 100 devem retornar `400`. Confirmar também que o DTO da página não contém CPF.

Estender testes de serviço/repositório existentes (`UsuarioServiceTest`/`UsuarioRepositoryTest`) para provar que a consulta separa ativos de inativos, retorna apenas os elementos da página solicitada e mantém ordem estável por `id`.

### Cenários de aceitação
- A primeira página de usuários ativos contém no máximo o tamanho solicitado e informa totais coerentes.
- `ativo=false` retorna inativos, sem misturá-los com os ativos.
- A interface solicita a próxima página e atualiza lista, indicador e botões anterior/próxima conforme `first`/`last`.
- Uma lista vazia mostra estado vazio; desativar/reativar o último registro da página não deixa a tela presa em uma página inexistente.
- O formulário de empréstimos continua recebendo a lista completa pelas rotas existentes.
- A suíte Maven continua passando após a adição dos testes de API e persistência.

# Delivery Steps

### ✓ Step 1: Adicionar consulta paginada de usuários no backend
O backend oferece um contrato paginado para consultar usuários ativos ou inativos sem alterar as rotas atuais.
- Em `UsuarioRepository`, adicionar consulta por estado com `Pageable`; preservar as consultas completas existentes.
- Em `UsuarioService`, disponibilizar a consulta paginada mantendo a separação entre controlador e acesso a dados.
- Em `UsuarioController`, adicionar `GET /usuarios/pagina` com parâmetros de estado, página e tamanho, validação alinhada aos históricos existentes e ordenação estável por `id`.
- Criar DTOs de página e resumo sem CPF, seguindo `PaginaEmprestimosResposta`.
- Cobrir contrato, parâmetros inválidos, filtro ativo/inativo e ausência de CPF em `UsuarioControllerTest` e testes de serviço/repositório.

### ✓ Step 2: Conectar as listas de usuários à paginação
As listas de ativos e inativos carregam e exibem uma página por vez, sem mudar os consumidores da lista completa.
- Atualizar `index.html` com controles acessíveis de página anterior/próxima e indicador para as listas de usuários.
- Alterar `app.js` para solicitar a página desejada, renderizar `content` e refletir `first`, `last` e `totalPages` nos controles.
- Remover o fluxo de “Mostrar todos” das listas paginadas e apresentar estado vazio quando não houver registros.
- Manter as chamadas completas a `/usuarios` usadas pelo seletor de novos empréstimos.
- Ao ativar/desativar um registro na última página, ajustar a página selecionada se o total diminuir.

### ✓ Step 3: Validar compatibilidade e limites da melhoria
A paginação funciona nos limites e as rotas existentes preservam o comportamento atual.
- Executar a suíte Maven existente com os novos testes de controlador, serviço e repositório.
- Conferir o contrato para páginas vazias, primeira/última página, tamanho máximo e filtros de estado.
- Confirmar no fluxo de empréstimos que o seletor continua recebendo usuários de todas as páginas por meio da rota legada preservada.
- Registrar como pendências separadas a paginação de outras coleções e a proteção de acesso necessária antes de exposição em rede.

### ✓ Step 4: Investigar e priorizar a próxima lacuna
Reexaminar as coleções grandes citadas como recomendação posterior e escolher uma melhoria concreta, sem ampliar o escopo além de um fluxo.
- Verificar como livros, exemplares disponíveis e opções de usuários/livros no formulário de empréstimos são consultados e exibidos.
- Comparar impacto, compatibilidade e padrões de paginação já existentes; documentar evidências e selecionar a lacuna de maior prioridade.
- Definir o resultado, arquivos, testes, fluxo visual afetado e etapas sequenciais para a implementação escolhida.

## Próxima melhoria: paginação do catálogo de livros

### Evidências e prioridade
- `LivrosController.listar()` e `listarInativos()` entregam coleções completas; `LivrosService` consulta `findByAtivoTrue()`/`findByAtivoFalse()` sem `Pageable`.
- `app.js` (`carregarLivros()` e `carregarLivrosInativos()`) cria controles de cadastro/ativação e exemplares para cada livro carregado, sem paginação.
- O seletor de empréstimo busca todos os exemplares disponíveis em `/livros/exemplares/disponiveis`; limitar esse fluxo diretamente pode ocultar opções válidas. As listagens de exemplares por livro só são consultadas quando a pessoa as abre.
- **Selecionada:** paginar apenas os catálogos administrativos de livros ativos e inativos, com ordenação estável por `id`, preservando `/livros`, `/livros/inativos` e `/livros/exemplares/disponiveis`.

### Resultado e limites
Cada listagem administrativa solicita e renderiza uma página de livros por vez, com navegação anterior/próxima e estado vazio. Operações de ativar/desativar devem manter a página selecionada válida; cadastros continuam atualizando a lista. A página conterá até 20 livros. Rotas completas e o formulário de empréstimo permanecem compatíveis.

### Arquivos e validação planejados
- `LivrosRepository`, `LivrosService`, `LivrosController` e DTOs de resumo/página: consulta por estado, `Pageable`, ordenação `id` ascendente e limites `page >= 0`, `1 <= size <= 100`.
- `LivrosControllerTest` e testes de serviço/repositório: contrato, metadados, filtro ativo/inativo, página e tamanho inválidos, ordenação e DTO sem campos desnecessários.
- `index.html`, `app.js` e `style.css`: controles acessíveis nas listas de livros ativos e inativos; não alterar a chamada completa usada no seletor de empréstimos.
- Gerar uma referência visual do catálogo com os controles e a navegação de página após a implementação.

### ✓ Step 5: Implementar paginação do catálogo de livros
Adicionar paginação server-side às listas administrativas sem modificar os consumidores das rotas completas.
- Implementar consulta paginada por estado no repositório, serviço e controlador, mantendo as rotas legadas.
- Criar DTOs de página e resumo e testar contrato, filtros, ordenação e validação de parâmetros.
- Conectar listas ativas/inativas da interface a páginas de 20 itens, incluindo estado vazio e ajuste de página após ativar/desativar.
- Manter intactos o seletor de empréstimos e os fluxos de exemplares.

### * Step 6: Validar e gerar referência visual
Confirmar compatibilidade e documentar visualmente o novo fluxo do catálogo.
- Executar testes direcionados e a suíte Maven, além de `node --check` e `git diff --check`.
- Verificar os limites de página, a lista vazia e a preservação da carga completa de exemplares disponíveis no formulário.
- Gerar uma referência visual que demonstre o catálogo paginado e seus controles.