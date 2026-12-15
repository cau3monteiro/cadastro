package com.example.cadastro.controller;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.service.LivrosService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivrosController.class)
@ContextConfiguration(classes = CadastroApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class LivrosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LivrosService livrosService;

    @Test
    void deveRetornarPaginaDeLivrosSemCamposDesnecessarios() throws Exception {
        LivrosModel livro = new LivrosModel();
        livro.setId(5L);
        livro.setNome("O Hobbit");
        PageRequest pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        when(livrosService.listarPaginado(true, pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));

        mockMvc.perform(get("/livros/pagina").param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(5))
                .andExpect(jsonPath("$.content[0].nome").value("O Hobbit"))
                .andExpect(jsonPath("$.content[0].ativo").value(true))
                .andExpect(jsonPath("$.content[0].cpf").doesNotExist())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(livrosService).listarPaginado(true, pageable);
    }

    @Test
    void deveRetornar400ParaParametrosDePaginacaoInvalidos() throws Exception {
        mockMvc.perform(get("/livros/pagina")
                        .param("ativo", "true")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/pagina")
                        .param("ativo", "false")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/livros/pagina")
                        .param("ativo", "true")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(livrosService);
    }

    @Test
    void deveAceitarTamanhoMaximoNaUltimaPagina() throws Exception {
        LivrosModel livro = new LivrosModel();
        livro.setId(201L);
        livro.setNome("Livro da última página");
        PageRequest pageable = PageRequest.of(2, 100, Sort.by(Sort.Direction.ASC, "id"));
        when(livrosService.listarPaginado(false, pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 201));

        mockMvc.perform(get("/livros/pagina")
                        .param("ativo", "false")
                        .param("page", "2")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(201))
                .andExpect(jsonPath("$.number").value(2))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        verify(livrosService).listarPaginado(false, pageable);
    }

    @Test
    void deveRetornarPaginaVaziaComMetadadosCoerentes() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        when(livrosService.listarPaginado(true, pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        mockMvc.perform(get("/livros/pagina").param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(livrosService).listarPaginado(true, pageable);
    }

    @Test
    void deveBuscarLivrosPorNomeComPaginacao() throws Exception {
        LivrosModel livro = new LivrosModel();
        livro.setId(5L);
        livro.setNome("O Hobbit");
        PageRequest pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        when(livrosService.buscarPaginado(true, "hobbit", pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));

        mockMvc.perform(get("/livros/pagina")
                        .param("ativo", "true")
                        .param("q", "  hobbit  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(5))
                .andExpect(jsonPath("$.content[0].nome").value("O Hobbit"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(livrosService).buscarPaginado(true, "hobbit", pageable);
    }

    @Test
    void deveRetornar204AoExcluirLivroSemHistorico() throws Exception {
        doNothing().when(livrosService).excluir(10L);

        mockMvc.perform(delete("/livros/10"))
                .andExpect(status().isNoContent());

        verify(livrosService).excluir(10L);
    }

    @Test
    void deveRetornar404QuandoLivroNaoExiste() throws Exception {
        doThrow(new EntityNotFoundException("Livro não encontrado"))
                .when(livrosService).excluir(999L);

        mockMvc.perform(delete("/livros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Livro não encontrado"));
    }

    @Test
    void deveRetornar409QuandoLivroPossuiHistorico() throws Exception {
        doThrow(new IllegalStateException(
                "Não é possível excluir um livro com histórico de empréstimos"
        )).when(livrosService).excluir(11L);

        mockMvc.perform(delete("/livros/11"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value(
                        "Não é possível excluir um livro com histórico de empréstimos"
                ));
    }
}
