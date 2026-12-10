package com.example.cadastro.service;

import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.entities.SituacaoEmprestimo;
import com.example.cadastro.repository.EmprestimoRepository;
import com.example.cadastro.repository.ExemplarRepository;
import com.example.cadastro.repository.LivrosRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivrosServiceTest {

    @Mock
    private LivrosRepository livrosRepository;

    @Mock
    private EmprestimoRepository emprestimoRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @Test
    void deveDelegarConsultaPaginadaAoRepositorio() {
        Pageable pageable = PageRequest.of(1, 10, Sort.by(Sort.Direction.ASC, "id"));
        Page<LivrosModel> pagina = new PageImpl<>(List.of(), pageable, 10);
        LivrosService livrosService = new LivrosService(
                livrosRepository,
                emprestimoRepository,
                exemplarRepository
        );
        when(livrosRepository.findByAtivo(false, pageable)).thenReturn(pagina);

        Page<LivrosModel> resultado = livrosService.listarPaginado(false, pageable);

        assertSame(pagina, resultado);
        verify(livrosRepository).findByAtivo(false, pageable);
    }

    @Test
    void deveDelegarBuscaPaginadaAoRepositorio() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        Page<LivrosModel> pagina = new PageImpl<>(List.of(), pageable, 0);
        when(livrosRepository.buscarPorAtivoENome(true, "hobbit", pageable))
                .thenReturn(pagina);

        LivrosService livrosService = new LivrosService(
                livrosRepository,
                emprestimoRepository,
                exemplarRepository
        );
        Page<LivrosModel> resultado =
                livrosService.buscarPaginado(true, "hobbit", pageable);

        assertSame(pagina, resultado);
        verify(livrosRepository)
                .buscarPorAtivoENome(true, "hobbit", pageable);
    }

    @Test
    void naoDeveDesativarLivroComEmprestimosAtivos() {
        Long livroId = 12L;
        LivrosModel livro = new LivrosModel();
        livro.setId(livroId);
        LivrosService livrosService = new LivrosService(
                livrosRepository,
                emprestimoRepository,
                mock(ExemplarRepository.class)
        );

        when(livrosRepository.buscarPorIdComBloqueio(livroId))
                .thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByExemplarLivroIdAndSituacao(
                livroId,
                SituacaoEmprestimo.ATIVO
        )).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> livrosService.desativar(livroId));

        verify(livrosRepository).buscarPorIdComBloqueio(livroId);
        verify(emprestimoRepository).existsByExemplarLivroIdAndSituacao(
                livroId,
                SituacaoEmprestimo.ATIVO
        );
        verify(livrosRepository, never()).save(any(LivrosModel.class));
    }
}
