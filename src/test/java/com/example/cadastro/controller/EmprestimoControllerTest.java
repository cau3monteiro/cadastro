package com.example.cadastro.controller;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.Emprestimo;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.entities.SituacaoEmprestimo;
import com.example.cadastro.entities.Usuario;
import com.example.cadastro.repository.EmprestimoRepository;
import com.example.cadastro.repository.ExemplarRepository;
import com.example.cadastro.repository.LivrosRepository;
import com.example.cadastro.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = CadastroApplication.class)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class EmprestimoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LivrosRepository livrosRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Test
    void deveSerializarDadosRelacionadosComOpenSessionInViewDesativado() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        String nomeUsuario = "Ana Silva " + sufixo;
        String nomeLivro = "O Hobbit " + sufixo;

        Usuario usuario = new Usuario();
        usuario.setNome(nomeUsuario);
        usuario.setEmail("ana-" + sufixo + "@example.com");
        usuario.setCpf(sufixo);
        usuario = usuarioRepository.save(usuario);

        LivrosModel livro = new LivrosModel();
        livro.setNome(nomeLivro);
        livro = livrosRepository.save(livro);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("TESTE-" + sufixo);
        exemplar = exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now());
        emprestimo = emprestimoRepository.save(emprestimo);

        mockMvc.perform(get("/emprestimos/ativos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath(
                        "$[?(@.id == " + emprestimo.getId() + ")].usuario.nome"
                ).value(nomeUsuario))
                .andExpect(jsonPath(
                        "$[?(@.id == " + emprestimo.getId() + ")].usuario.cpf"
                ).doesNotExist())
                .andExpect(jsonPath(
                        "$[?(@.id == " + emprestimo.getId() + ")].exemplar.livro.nome"
                ).value(nomeLivro))
                .andExpect(jsonPath(
                        "$[?(@.id == " + emprestimo.getId() + ")].exemplar.codigoPatrimonio"
                ).value("TESTE-" + sufixo));
    }

    @Test
    void deveRetornar404QuandoUsuarioNaoExisteAoConsultarAtrasados() throws Exception {
        long usuarioId = 999_999_999L;

        mockMvc.perform(get("/emprestimos/usuario/{usuarioId}/atrasados", usuarioId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado"));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/atrasados/pagina",
                        usuarioId
                ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado"));
    }

    @Test
    void deveSerializarRelacionamentosNosListadosDeEmprestimos() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("atrasado-" + sufixo, sufixo);
        LivrosModel livro = new LivrosModel();
        livro.setNome("Livro atrasado " + sufixo);
        livro = livrosRepository.save(livro);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("ATRASADO-" + sufixo);
        exemplar = exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now().minusDays(20));
        emprestimo = emprestimoRepository.save(emprestimo);

        mockMvc.perform(get("/emprestimos/atrasados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + emprestimo.getId() +
                        ")].usuario.nome").value("atrasado-" + sufixo))
                .andExpect(jsonPath("$[?(@.id == " + emprestimo.getId() +
                        ")].exemplar.livro.nome").value("Livro atrasado " + sufixo));

        mockMvc.perform(get("/emprestimos/usuario/{usuarioId}/atrasados", usuario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(emprestimo.getId()))
                .andExpect(jsonPath("$[0].exemplar.codigoPatrimonio")
                        .value("ATRASADO-" + sufixo));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/atrasados/pagina",
                        usuario.getId()
                ).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(emprestimo.getId()))
                .andExpect(jsonPath("$.content[0].usuario.nome")
                        .value("atrasado-" + sufixo))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/emprestimos/usuario/{usuarioId}", usuario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usuario.nome").value("atrasado-" + sufixo))
                .andExpect(jsonPath("$[0].exemplar.livro.nome")
                        .value("Livro atrasado " + sufixo));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/pagina",
                        usuario.getId()
                ).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(emprestimo.getId()))
                .andExpect(jsonPath("$.content[0].exemplar.livro.nome")
                        .value("Livro atrasado " + sufixo))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void devePaginarListaComFiltrosDoHistorico() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("pagina-geral-" + sufixo, sufixo);
        Emprestimo emprestimo = criarEmprestimo(
                usuario,
                sufixo,
                "PAGINA-GERAL"
        );

        mockMvc.perform(get("/emprestimos/pagina")
                        .param("page", "0")
                        .param("size", "20")
                        .param("usuarioId", usuario.getId().toString())
                        .param("situacao", SituacaoEmprestimo.ATIVO.name())
                        .param("q", "pagina-geral"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(emprestimo.getId()))
                .andExpect(jsonPath("$.content[0].usuario.nome")
                        .value("pagina-geral-" + sufixo))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void deveValidarParametrosDaListaPaginada() throws Exception {
        mockMvc.perform(get("/emprestimos/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
                ));

        mockMvc.perform(get("/emprestimos/pagina")
                        .param("dataInicio", "2026-02-10")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A data inicial não pode ser posterior à data final"
                ));
    }

    @Test
    void deveRetornar404NaConsultaPaginadaQuandoUsuarioNaoExiste() throws Exception {
        mockMvc.perform(get("/emprestimos/usuario/{usuarioId}/pagina", 999_999_999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado"));
    }

    @Test
    void deveFiltrarEmprestimosPorUsuarioPorPeriodo() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("usuario-periodo-" + sufixo, sufixo);

        Emprestimo dentro = criarEmprestimo(usuario, sufixo, "PERIODO");
        dentro.iniciar(
                dentro.getExemplar(),
                usuario,
                LocalDate.of(2026, 1, 20)
        );
        emprestimoRepository.save(dentro);

        Emprestimo fora = criarEmprestimo(usuario, sufixo, "FORA");
        fora.iniciar(
                fora.getExemplar(),
                usuario,
                LocalDate.of(2026, 2, 10)
        );
        emprestimoRepository.save(fora);

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/pagina",
                        usuario.getId()
                )
                        .param("dataInicio", "2026-01-15")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + dentro.getId() + ")]")
                        .exists())
                .andExpect(jsonPath("$.content[?(@.id == " + fora.getId() + ")]")
                        .doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/pagina",
                        usuario.getId()
                )
                        .param("dataInicio", "2026-02-10")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A data inicial não pode ser posterior à data final"
                ));
    }

    @Test
    void deveFiltrarHistoricoPorPeriodoDeEmprestimo() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("periodo-" + sufixo, sufixo);
        Emprestimo anterior = criarEmprestimo(usuario, sufixo, "ANTERIOR");
        anterior.iniciar(
                anterior.getExemplar(),
                usuario,
                LocalDate.of(2026, 1, 10)
        );
        emprestimoRepository.save(anterior);

        Emprestimo dentroDoPeriodo = criarEmprestimo(usuario, sufixo, "PERIODO");
        dentroDoPeriodo.iniciar(
                dentroDoPeriodo.getExemplar(),
                usuario,
                LocalDate.of(2026, 1, 20)
        );
        emprestimoRepository.save(dentroDoPeriodo);

        Emprestimo posterior = criarEmprestimo(usuario, sufixo, "POSTERIOR");
        posterior.iniciar(
                posterior.getExemplar(),
                usuario,
                LocalDate.of(2026, 2, 10)
        );
        emprestimoRepository.save(posterior);

        mockMvc.perform(get("/emprestimos/historico")
                        .param("dataInicio", "2026-01-15")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(dentroDoPeriodo.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("dataInicio", "2026-02-01")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A data inicial não pode ser posterior à data final"
                ));
    }

    @Test
    void deveBuscarEmprestimosPorUsuarioPorLivroOuPatrimonio() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("usuario-pagina-" + sufixo, sufixo);
        Emprestimo encontrado = criarEmprestimo(
                usuario,
                sufixo,
                "EXCLUSIVO"
        );
        criarEmprestimo(usuario, sufixo, "COMUM");

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/pagina",
                        usuario.getId()
                )
                        .param("q", "exclusivo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/pagina",
                        usuario.getId()
                )
                        .param("q", "HIST-EXCLUSIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deveCalcularMultaTotalSemCarregarRelacionamentosDosEmprestimos() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("multa-total-" + sufixo, sufixo);
        criarEmprestimoAtrasado(usuario, sufixo, "ATRASADO", 20);
        criarEmprestimo(usuario, sufixo, "NO-PRAZO");

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/multa-total",
                        usuario.getId()
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(26.0));
    }

    @Test
    void devePaginarEmprestimosAtrasadosDoMaisAntigoAoMaisRecente() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("paginas-atraso-" + sufixo, sufixo);
        Emprestimo maisAntigo = criarEmprestimoAtrasado(usuario, sufixo, "A", 30);
        Emprestimo intermediario = criarEmprestimoAtrasado(usuario, sufixo, "B", 20);
        Emprestimo maisRecente = criarEmprestimoAtrasado(usuario, sufixo, "C", 10);

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(maisAntigo.getId()))
                .andExpect(jsonPath("$.content[1].id").value(intermediario.getId()))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(maisRecente.getId()))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void deveFiltrarAtrasadosPorPeriodoDaDevolucaoPrevista() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("atrasados-periodo-" + sufixo, sufixo);
        criarEmprestimoAtrasado(usuario, sufixo, "ANTES", 30);
        Emprestimo meio = criarEmprestimoAtrasado(usuario, sufixo, "MEIO", 20);
        criarEmprestimoAtrasado(usuario, sufixo, "DEPOIS", 10);

        String inicio = meio.getDataPrevistaDevolucao().toString();
        String fim = meio.getDataPrevistaDevolucao().toString();

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("dataPrevistaInicio", inicio)
                        .param("dataPrevistaFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(meio.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("dataPrevistaInicio", "2026-02-10")
                        .param("dataPrevistaFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A data inicial não pode ser posterior à data final"
                ));
    }

    @Test
    void deveBuscarEmprestimosAtrasadosPorUsuarioLivroOuPatrimonio() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("atrasado-busca-" + sufixo, sufixo);
        Emprestimo encontrado = criarEmprestimoAtrasado(
                usuario,
                sufixo,
                "EXCLUSIVO",
                30
        );
        criarEmprestimoAtrasado(usuario, sufixo, "COMUM", 20);

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("q", "exclusivo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/emprestimos/atrasados/pagina")
                        .param("q", "atrasado-busca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get(
                        "/emprestimos/usuario/{usuarioId}/atrasados/pagina",
                        usuario.getId()
                ).param("q", "PAGINA-ATRASO-EXCLUSIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deveRetornar409QuandoExemplarJaEstaEmprestado() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );

        Usuario usuario = new Usuario();
        usuario.setNome("Bruno " + sufixo);
        usuario.setEmail("bruno-" + sufixo + "@example.com");
        usuario.setCpf(sufixo);
        usuario = usuarioRepository.save(usuario);

        LivrosModel livro = new LivrosModel();
        livro.setNome("Fundação " + sufixo);
        livro = livrosRepository.save(livro);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("CONFLITO-" + sufixo);
        exemplar = exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now());
        emprestimoRepository.save(emprestimo);

        mockMvc.perform(post("/emprestimos")
                        .param("exemplarId", exemplar.getId().toString())
                        .param("usuarioId", usuario.getId().toString()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.erro").value("Este exemplar já está emprestado"));
    }

    @Test
    void devePaginarHistoricoOrdenadoEAplicarFiltrosNoBanco() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("historico-" + sufixo, sufixo);
        String cpfOutroUsuario = sufixo.substring(0, sufixo.length() - 1) +
                ((Character.digit(sufixo.charAt(sufixo.length() - 1), 10) + 1) % 10);
        Usuario outroUsuario = criarUsuario("outro-" + sufixo, cpfOutroUsuario);

        Emprestimo devolvido = criarEmprestimo(usuario, sufixo, "DEVOLVIDO");
        devolvido.registrarDevolucao(LocalDate.now());
        emprestimoRepository.save(devolvido);
        criarEmprestimo(usuario, sufixo, "ATIVO");
        criarEmprestimo(outroUsuario, sufixo, "OUTRO");

        mockMvc.perform(get("/emprestimos/historico")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id")
                        .value(emprestimoRepository.findAll().stream()
                                .mapToLong(Emprestimo::getId)
                                .max()
                                .orElseThrow()))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("usuarioId", usuario.getId().toString())
                        .param("situacao", SituacaoEmprestimo.DEVOLVIDO.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(devolvido.getId()))
                .andExpect(jsonPath("$.content[0].situacao").value("DEVOLVIDO"))
                .andExpect(jsonPath("$.content[0].usuario.nome")
                        .value("historico-" + sufixo));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("usuarioId", usuario.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("situacao", SituacaoEmprestimo.ATIVO.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void deveBuscarHistoricoPorUsuarioLivroOuPatrimonioComFiltros() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("busca-historico-" + sufixo, sufixo);
        Emprestimo encontrado = criarEmprestimo(
                usuario,
                sufixo,
                "EXCLUSIVO"
        );
        Emprestimo outro = criarEmprestimo(usuario, sufixo, "COMUM");

        mockMvc.perform(get("/emprestimos/historico")
                        .param("q", "exclusivo")
                        .param("usuarioId", usuario.getId().toString())
                        .param("situacao", SituacaoEmprestimo.ATIVO.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.content[0].exemplar.codigoPatrimonio")
                        .value("HIST-EXCLUSIVO-" + sufixo));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("q", "busca-historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/emprestimos/historico")
                        .param("q", "livro exclusivo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()));
    }

    @Test
    void devePaginarSomenteEmprestimosAtivosDoMaisRecenteParaOMaisAntigo() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("ativos-" + sufixo, sufixo);

        Emprestimo primeiro = criarEmprestimo(usuario, sufixo, "ATIVO-1");
        Emprestimo segundo = criarEmprestimo(usuario, sufixo, "ATIVO-2");
        Emprestimo terceiro = criarEmprestimo(usuario, sufixo, "ATIVO-3");
        Emprestimo devolvido = criarEmprestimo(usuario, sufixo, "DEVOLVIDO-ATIVO");
        devolvido.registrarDevolucao(LocalDate.now());
        emprestimoRepository.save(devolvido);

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(terceiro.getId()))
                .andExpect(jsonPath("$.content[1].id").value(segundo.getId()))
                .andExpect(jsonPath("$.content[0].situacao").value("ATIVO"))
                .andExpect(jsonPath("$.content[0].usuario.nome")
                        .value("ativos-" + sufixo))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(primeiro.getId()))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void deveBuscarEmprestimosAtivosPorUsuarioLivroOuPatrimonio() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("ativo-busca-" + sufixo, sufixo);
        Emprestimo encontrado = criarEmprestimo(
                usuario,
                sufixo,
                "EXCLUSIVO"
        );
        criarEmprestimo(usuario, sufixo, "COMUM");

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("q", "exclusivo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("q", "ativo-busca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("q", "HIST-EXCLUSIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(encontrado.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deveFiltrarEmprestimosAtivosPorPeriodoDaDataDeEmprestimo() throws Exception {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario usuario = criarUsuario("ativos-periodo-" + sufixo, sufixo);
        Emprestimo dentro = criarEmprestimo(usuario, sufixo, "PERIODO");
        dentro.iniciar(
                dentro.getExemplar(),
                usuario,
                LocalDate.of(2026, 1, 20)
        );
        emprestimoRepository.save(dentro);

        Emprestimo fora = criarEmprestimo(usuario, sufixo, "FORA");
        fora.iniciar(
                fora.getExemplar(),
                usuario,
                LocalDate.of(2026, 2, 10)
        );
        emprestimoRepository.save(fora);

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("dataInicio", "2026-01-15")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + dentro.getId() + ")]")
                        .exists())
                .andExpect(jsonPath("$.content[?(@.id == " + fora.getId() + ")]")
                        .doesNotExist());

        mockMvc.perform(get("/emprestimos/ativos/pagina")
                        .param("dataInicio", "2026-02-10")
                        .param("dataFim", "2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A data inicial não pode ser posterior à data final"
                ));
    }

    @Test
    void deveRejeitarTamanhoDePaginaForaDoLimite() throws Exception {
        mockMvc.perform(get("/emprestimos/historico").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
                ));
    }

    @Test
    void deveRejeitarPaginaAtivaComIndiceNegativo() throws Exception {
        mockMvc.perform(get("/emprestimos/ativos/pagina").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
                ));
    }

    private Usuario criarUsuario(String nome, String cpf) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(nome + "@example.com");
        usuario.setCpf(cpf);
        return usuarioRepository.save(usuario);
    }

    private Emprestimo criarEmprestimo(Usuario usuario, String sufixo, String identificador) {
        LivrosModel livro = new LivrosModel();
        livro.setNome("Livro " + identificador + " " + sufixo);
        livro = livrosRepository.save(livro);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("HIST-" + identificador + "-" + sufixo);
        exemplar = exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now());
        return emprestimoRepository.save(emprestimo);
    }

    private Emprestimo criarEmprestimoAtrasado(
            Usuario usuario,
            String sufixo,
            String identificador,
            int diasDesdeEmprestimo
    ) {
        LivrosModel livro = new LivrosModel();
        livro.setNome("Atrasado " + identificador + " " + sufixo);
        livro = livrosRepository.save(livro);

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("PAGINA-ATRASO-" + identificador + "-" + sufixo);
        exemplar = exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now().minusDays(diasDesdeEmprestimo));
        return emprestimoRepository.save(emprestimo);
    }
}
