package com.example.cadastro.service;

import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.entities.SituacaoEmprestimo;
import com.example.cadastro.repository.EmprestimoRepository;
import com.example.cadastro.repository.ExemplarRepository;
import com.example.cadastro.repository.LivrosRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LivrosService {

    private final LivrosRepository livrosRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ExemplarRepository exemplarRepository;

    public LivrosService(
            LivrosRepository livrosRepository,
            EmprestimoRepository emprestimoRepository,
            ExemplarRepository exemplarRepository
    ) {
        this.livrosRepository = livrosRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
    }

    @Transactional(readOnly = true)
    public List<LivrosModel> listar() {
        return livrosRepository.findByAtivoTrue();
    }

    @Transactional(readOnly = true)
    public List<LivrosModel> listarDisponiveis() {
        return livrosRepository.findDisponiveis(SituacaoEmprestimo.ATIVO);
    }

    @Transactional(readOnly = true)
    public List<LivrosModel> listarInativos() {
        return livrosRepository.findByAtivoFalse();
    }

    @Transactional(readOnly = true)
    public Page<LivrosModel> listarPaginado(boolean ativo, Pageable pageable) {
        return livrosRepository.findByAtivo(ativo, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LivrosModel> buscarPaginado(
            boolean ativo,
            String termo,
            Pageable pageable
    ) {
        return livrosRepository.buscarPorAtivoENome(
                ativo,
                termo,
                pageable
        );
    }


    @Transactional
    public LivrosModel cadastrar(LivrosModel livro) {
        // O ID é criado pelo banco, não deve vir definido pelo cliente.
        livro.setId(null);
        livro.setAtivo(true);
        return livrosRepository.save(livro);
    }

    @Transactional
    public boolean desativar(Long livroId) {
        LivrosModel livro = livrosRepository.buscarPorIdComBloqueio(livroId)
                .orElse(null);

        if (livro == null) {
            return false;
        }

        if (emprestimoRepository.existsByExemplarLivroIdAndSituacao(
                livroId,
                SituacaoEmprestimo.ATIVO
        )) {
            throw new IllegalStateException(
                    "Não é possível desativar um livro com empréstimos ativos"
            );
        }

        livro.setAtivo(false);
        livrosRepository.save(livro);
        return true;
    }

    @Transactional
    public boolean ativar(Long livroId) {
        LivrosModel livro = livrosRepository.buscarPorIdComBloqueio(livroId)
                .orElse(null);

        if (livro == null) {
            return false;
        }

        livro.setAtivo(true);
        livrosRepository.save(livro);
        return true;
    }

    @Transactional
    public void excluir(Long livroId) {
        LivrosModel livro = livrosRepository.findById(livroId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Livro não encontrado"));

        // Preserva o histórico de empréstimos e pagamentos associado ao livro.
        if (emprestimoRepository.existsByLivroId(livroId)) {
            throw new IllegalStateException(
                    "Não é possível excluir um livro com histórico de empréstimos"
            );
        }

        exemplarRepository.excluirPorLivroId(livroId);
        livrosRepository.delete(livro);
    }
}
