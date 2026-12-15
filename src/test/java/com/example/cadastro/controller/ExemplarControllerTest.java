package com.example.cadastro.controller;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.service.ExemplarService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import com.example.cadastro.dto.ExemplarResumo;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExemplarController.class)
@ContextConfiguration(classes = CadastroApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class ExemplarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExemplarService exemplarService;

    @Test
    void deveCadastrarExemplarERetornar201() throws Exception {
        LivrosModel livro = new LivrosModel();
        livro.setId(10L);
        livro.setNome("O Hobbit");

        Exemplar exemplar = new Exemplar();
        exemplar.setId(20L);
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("EX-001");

        when(exemplarService.cadastrar(10L, "EX-001")).thenReturn(exemplar);

        mockMvc.perform(post("/livros/10/exemplares")
                        .param("codigoPatrimonio", "EX-001"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.livro.id").value(10));

        verify(exemplarService).cadastrar(10L, "EX-001");
    }

    @Test
    void deveRetornar400QuandoCodigoPatrimonioForVazio() throws Exception {
        when(exemplarService.cadastrar(10L, " "))
                .thenThrow(new IllegalArgumentException("Código de patrimônio é obrigatório"));

        mockMvc.perform(post("/livros/10/exemplares")
                        .param("codigoPatrimonio", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Código de patrimônio é obrigatório"));
    }

    @Test
    void deveRetornar404QuandoLivroNaoExiste() throws Exception {
        when(exemplarService.cadastrar(999L, "EX-999"))
                .thenThrow(new EntityNotFoundException("Livro não encontrado"));

        mockMvc.perform(post("/livros/999/exemplares")
                        .param("codigoPatrimonio", "EX-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Livro não encontrado"));
    }

    @Test
    void deveRetornar400QuandoCodigoPatrimonioNaoForInformado() throws Exception {
        mockMvc.perform(post("/livros/10/exemplares"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "Parâmetro obrigatório ausente: codigoPatrimonio"
                ));

        verifyNoInteractions(exemplarService);
    }

    @Test
    void deveRetornar204AoDesativarExemplar() throws Exception {
        when(exemplarService.desativar(10L, 20L)).thenReturn(true);

        mockMvc.perform(patch("/livros/10/exemplares/20/desativacao"))
                .andExpect(status().isNoContent());

        verify(exemplarService).desativar(10L, 20L);
    }

    @Test
    void deveRetornar404AoDesativarExemplarDeOutroLivro() throws Exception {
        when(exemplarService.desativar(10L, 20L)).thenReturn(false);

        mockMvc.perform(patch("/livros/10/exemplares/20/desativacao"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar409AoDesativarExemplarEmprestado() throws Exception {
        when(exemplarService.desativar(10L, 20L))
                .thenThrow(new IllegalStateException(
                        "Não é possível desativar um exemplar emprestado"
                ));

        mockMvc.perform(patch("/livros/10/exemplares/20/desativacao"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value(
                        "Não é possível desativar um exemplar emprestado"
                ));
    }

    @Test
    void deveRetornar204AoAtivarExemplar() throws Exception {
        when(exemplarService.ativar(10L, 20L)).thenReturn(true);

        mockMvc.perform(patch("/livros/10/exemplares/20/ativacao"))
                .andExpect(status().isNoContent());

        verify(exemplarService).ativar(10L, 20L);
    }

    @Test
    void deveRetornar409AoAtivarExemplarDeLivroInativo() throws Exception {
        when(exemplarService.ativar(10L, 20L))
                .thenThrow(new IllegalStateException(
                        "Não é possível reativar um exemplar de um livro inativo"
                ));

        mockMvc.perform(patch("/livros/10/exemplares/20/ativacao"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value(
                        "Não é possível reativar um exemplar de um livro inativo"
                ));
    }

    @Test
    void deveRetornarPaginaDeExemplaresAtivosComDisponibilidade() throws Exception {
        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        ExemplarResumo resumo = new ExemplarResumo(
                20L,
                10L,
                "O Hobbit",
                "EX-001",
                true
        );
        when(exemplarService.listarResumoAtivosPorLivroPaginado(10L, pageable))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/10/exemplares/resumo/pagina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.content[0].disponivel").value(true))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(exemplarService).listarResumoAtivosPorLivroPaginado(10L, pageable);
    }

    @Test
    void deveRetornar400ParaPaginacaoDeExemplaresInvalida() throws Exception {
        mockMvc.perform(get("/livros/10/exemplares/resumo/pagina")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/10/exemplares/inativos/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(exemplarService);
    }

    @Test
    void deveBuscarExemplaresAtivosPorCodigoPatrimonial() throws Exception {
        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        ExemplarResumo resumo = new ExemplarResumo(
                20L,
                10L,
                "O Hobbit",
                "EX-001",
                true
        );
        when(exemplarService.buscarResumoAtivosPorLivroPaginado(
                10L,
                "ex-",
                pageable
        ))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/10/exemplares/resumo/pagina")
                        .param("q", "  ex-  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.content[0].disponivel").value(true))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(exemplarService).buscarResumoAtivosPorLivroPaginado(
                10L,
                "ex-",
                pageable
        );
    }

    @Test
    void devePaginarExemplaresAtivosPorCodigoPatrimonial() throws Exception {
        LivrosModel livro = new LivrosModel();
        livro.setId(10L);
        livro.setNome("O Hobbit");

        Exemplar exemplar = new Exemplar();
        exemplar.setId(20L);
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio("EX-001");
        exemplar.setAtivo(true);

        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        when(exemplarService.listarAtivosPorLivroPaginado(
                10L,
                "ex",
                pageable
        ))
                .thenReturn(new PageImpl<>(List.of(exemplar), pageable, 1));

        mockMvc.perform(get("/livros/10/exemplares/ativos/pagina")
                        .param("q", "ex"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.content[0].livro.id").value(10))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(exemplarService).listarAtivosPorLivroPaginado(
                10L,
                "ex",
                pageable
        );
    }

    @Test
    void deveValidarPaginacaoDosExemplaresAtivos() throws Exception {
        mockMvc.perform(get("/livros/10/exemplares/ativos/pagina")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/10/exemplares/ativos/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(exemplarService);
    }

    @Test
    void deveBuscarExemplaresInativosPorCodigoPatrimonial() throws Exception {
        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        ExemplarResumo resumo = new ExemplarResumo(
                21L,
                10L,
                "O Hobbit",
                "OLD-002",
                false
        );
        when(exemplarService.buscarInativosPorLivroPaginado(
                10L,
                "old",
                pageable
        ))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/10/exemplares/inativos/pagina")
                        .param("q", "old"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("OLD-002"))
                .andExpect(jsonPath("$.content[0].disponivel").value(false))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(exemplarService).buscarInativosPorLivroPaginado(
                10L,
                "old",
                pageable
        );
    }

    @Test
    void deveRetornarPaginaDeExemplaresDisponiveis() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20);
        ExemplarResumo resumo = new ExemplarResumo(
                20L,
                10L,
                "O Hobbit",
                "EX-001",
                true
        );
        when(exemplarService.listarTodosDisponiveisPaginado(pageable))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/exemplares/disponiveis/pagina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.content[0].livroNome").value("O Hobbit"))
                .andExpect(jsonPath("$.content[0].disponivel").value(true))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(exemplarService).listarTodosDisponiveisPaginado(pageable);
    }

    @Test
    void deveValidarPaginacaoDosExemplaresDisponiveis() throws Exception {
        mockMvc.perform(get("/livros/exemplares/disponiveis/pagina")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/exemplares/disponiveis/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(exemplarService);
    }

    @Test
    void devePaginarExemplaresDisponiveisPorLivroComBusca() throws Exception {
        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        ExemplarResumo resumo = new ExemplarResumo(
                20L,
                10L,
                "O Hobbit",
                "EX-001",
                true
        );
        when(exemplarService.listarDisponiveisPorLivroPaginado(
                10L,
                "ex",
                pageable
        ))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/10/exemplares/disponiveis/pagina")
                        .param("q", "ex"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(20))
                .andExpect(jsonPath("$.content[0].livroId").value(10))
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.content[0].disponivel").value(true))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(exemplarService).listarDisponiveisPorLivroPaginado(
                10L,
                "ex",
                pageable
        );
    }

    @Test
    void deveValidarPaginacaoDosExemplaresDisponiveisPorLivro() throws Exception {
        mockMvc.perform(get("/livros/10/exemplares/disponiveis/pagina")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/10/exemplares/disponiveis/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(exemplarService);
    }

    @Test
    void deveBuscarExemplaresDisponiveisPorLivroOuPatrimonio() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20);
        ExemplarResumo resumo = new ExemplarResumo(
                20L,
                10L,
                "O Hobbit",
                "EX-001",
                true
        );
        when(exemplarService.buscarTodosDisponiveisPaginado("hobbit", pageable))
                .thenReturn(new PageImpl<>(List.of(resumo), pageable, 1));

        mockMvc.perform(get("/livros/exemplares/disponiveis/pagina")
                        .param("q", "  hobbit  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].livroNome").value("O Hobbit"))
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-001"))
                .andExpect(jsonPath("$.content[0].disponivel").value(true))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(exemplarService)
                .buscarTodosDisponiveisPaginado("hobbit", pageable);
    }
}
