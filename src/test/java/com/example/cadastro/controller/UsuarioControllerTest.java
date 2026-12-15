package com.example.cadastro.controller;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.Usuario;
import com.example.cadastro.dto.PagamentoMultaResumo;
import com.example.cadastro.service.PagamentoMultaService;
import com.example.cadastro.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@ContextConfiguration(classes = CadastroApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private PagamentoMultaService pagamentoMultaService;

    @Test
    void deveRetornar400QuandoCpfForInvalido() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Silva",
                                  "email": "ana@example.com",
                                  "cpf": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "O CPF deve conter exatamente 11 dígitos"
                ));

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveRetornar409QuandoBancoRejeitarCadastro() throws Exception {
        when(usuarioService.criar(any(Usuario.class)))
                .thenThrow(new DataIntegrityViolationException("CPF duplicado"));

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Silva",
                                  "email": "ana@example.com",
                                  "cpf": "12345678900"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deveRetornarErroPadronizadoQuandoJsonForInvalido() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "Corpo da requisição inválido."
                ));

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveRetornar404PadronizadoQuandoRotaNaoExistir() throws Exception {
        mockMvc.perform(get("/rota-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Rota não encontrada."));
    }

    @Test
    void deveRetornar405PadronizadoQuandoMetodoNaoForSuportado() throws Exception {
        mockMvc.perform(put("/usuarios"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.erro").value("Método HTTP não permitido."));

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveRetornar415PadronizadoQuandoTipoDeConteudoNaoForSuportado() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("""
                                {
                                  "nome": "Ana Silva",
                                  "email": "ana@example.com",
                                  "cpf": "12345678900"
                                }
                                """))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.erro").value(
                        "Tipo de conteúdo não suportado."
                ));

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveAceitarCpfNoCadastroSemRetornaLoNaResposta() throws Exception {
        when(usuarioService.criar(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Silva",
                                  "email": "ana@example.com",
                                  "cpf": "12345678900"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Ana Silva"))
                .andExpect(jsonPath("$.cpf").doesNotExist());

        verify(usuarioService).criar(argThat(usuario ->
                "12345678900".equals(usuario.getCpf())
        ));
    }

    @Test
    void naoDeveRetornarCpfAoConsultarUsuario() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana Silva");
        usuario.setEmail("ana@example.com");
        usuario.setCpf("12345678900");
        when(usuarioService.buscarPorId(1L)).thenReturn(java.util.Optional.of(usuario));

        mockMvc.perform(get("/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Silva"))
                .andExpect(jsonPath("$.cpf").doesNotExist());
    }

    @Test
    void deveRetornarPaginaDeUsuariosSemCpfEComMetadados() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana Silva");
        usuario.setEmail("ana@example.com");
        usuario.setCpf("12345678900");

        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        when(usuarioService.listarPaginado(eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(usuario), pageable, 41));

        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].nome").value("Ana Silva"))
                .andExpect(jsonPath("$.content[0].email").value("ana@example.com"))
                .andExpect(jsonPath("$.content[0].cpf").doesNotExist())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(41))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        verify(usuarioService).listarPaginado(eq(true), argThat(argumento ->
                argumento.getPageNumber() == 0
                        && argumento.getPageSize() == 20
                        && Sort.by(Sort.Direction.ASC, "id").equals(argumento.getSort())
        ));
    }

    @Test
    void deveFiltrarUsuariosInativosNaConsultaPaginada() throws Exception {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        when(usuarioService.listarPaginado(eq(false), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(usuarioService).listarPaginado(eq(false), any(Pageable.class));
    }

    @Test
    void deveAceitarTamanhoMaximoEIndicarUltimaPagina() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(201L);
        usuario.setNome("Ana Silva");
        usuario.setEmail("ana@example.com");

        Pageable pageable = PageRequest.of(2, 100, Sort.by(Sort.Direction.ASC, "id"));
        when(usuarioService.listarPaginado(eq(false), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(usuario), pageable, 201));

        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "false")
                        .param("page", "2")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(2))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        verify(usuarioService).listarPaginado(eq(false), argThat(argumento ->
                argumento.getPageNumber() == 2
                        && argumento.getPageSize() == 100
                        && Sort.by(Sort.Direction.ASC, "id").equals(argumento.getSort())
        ));
    }

    @Test
    void deveRetornar400QuandoNumeroDaPaginaForNegativo() throws Exception {
        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "true")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveRetornar400QuandoTamanhoDaPaginaForZero() throws Exception {
        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "true")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveRetornar400QuandoTamanhoDaPaginaExceder100() throws Exception {
        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "true")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveBuscarUsuariosPorNomeOuEmailComPaginacao() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Ana Silva");
        usuario.setEmail("ana@example.com");

        Pageable pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "id")
        );
        when(usuarioService.buscarPaginado(true, "ana", pageable))
                .thenReturn(new PageImpl<>(List.of(usuario), pageable, 1));

        mockMvc.perform(get("/usuarios/pagina")
                        .param("ativo", "true")
                        .param("q", "  ana  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].nome").value("Ana Silva"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(usuarioService).buscarPaginado(true, "ana", pageable);
    }

    @Test
    void devePaginarPagamentosDoUsuario() throws Exception {
        Pageable pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "dataPagamento")
                        .and(Sort.by(Sort.Direction.ASC, "id"))
        );
        PagamentoMultaResumo pagamento = new PagamentoMultaResumo(
                10L,
                new BigDecimal("5.00"),
                LocalDate.of(2026, 11, 3),
                4L,
                "O Hobbit",
                "EX-004"
        );
        when(pagamentoMultaService.listarResumoPagamentosPorUsuario(
                1L,
                pageable
        ))
                .thenReturn(new PageImpl<>(List.of(pagamento), pageable, 1));

        mockMvc.perform(get("/usuarios/1/pagamentos/pagina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].emprestimoId").value(4))
                .andExpect(jsonPath("$.content[0].livroNome").value("O Hobbit"))
                .andExpect(jsonPath("$.content[0].codigoPatrimonio").value("EX-004"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(pagamentoMultaService)
                .listarResumoPagamentosPorUsuario(1L, pageable);
    }

    @Test
    void deveRejeitarPaginacaoInvalidaDosPagamentosDoUsuario() throws Exception {
        mockMvc.perform(get("/usuarios/1/pagamentos/pagina")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(
                        "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
                ));

        verifyNoInteractions(pagamentoMultaService);
    }

    @Test
    void deveRetornar404QuandoUsuarioDosPagamentosNaoExiste() throws Exception {
        Pageable pageable = PageRequest.of(
                0,
                20,
                Sort.by(Sort.Direction.ASC, "dataPagamento")
                        .and(Sort.by(Sort.Direction.ASC, "id"))
        );
        when(pagamentoMultaService.listarResumoPagamentosPorUsuario(
                999L,
                pageable
        ))
                .thenThrow(new EntityNotFoundException("Usuário não encontrado."));

        mockMvc.perform(get("/usuarios/999/pagamentos/pagina"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Usuário não encontrado."));

        verify(pagamentoMultaService)
                .listarResumoPagamentosPorUsuario(999L, pageable);
    }
}
