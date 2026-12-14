package com.example.cadastro.service;

import com.example.cadastro.dto.ExemplarResumo;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.entities.SituacaoEmprestimo;
import com.example.cadastro.repository.EmprestimoRepository;
import com.example.cadastro.repository.ExemplarRepository;
import com.example.cadastro.repository.LivrosRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExemplarService {

    private final ExemplarRepository exemplarRepository;
    private final LivrosRepository livrosRepository;
    private final EmprestimoRepository emprestimoRepository;

    public ExemplarService(
            ExemplarRepository exemplarRepository,
            LivrosRepository livrosRepository,
            EmprestimoRepository emprestimoRepository) {
        this.exemplarRepository = exemplarRepository;
        this.livrosRepository = livrosRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional
    public Exemplar cadastrar(Long livroId, String codigoPatrimonio) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException("Código de patrimônio é obrigatório");
        }

        String codigoNormalizado = codigoPatrimonio.trim();

        if (exemplarRepository.existsByCodigoPatrimonio(codigoNormalizado)) {
            throw new IllegalStateException("Já existe um exemplar com esse código");
        }

        LivrosModel livro = livrosRepository.findById(livroId)
                .orElseThrow(() -> new EntityNotFoundException("Livro não encontrado"));

        if (!livro.isAtivo()) {
            throw new IllegalStateException("Não é possível cadastrar exemplar para um livro inativo");
        }

        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio(codigoNormalizado);

        return exemplarRepository.save(exemplar);
    }

    @Transactional(readOnly = true)
    public List<Exemplar> listarAtivosPorLivro(Long livroId) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.findAtivosPorLivro(livroId);
    }

    @Transactional(readOnly = true)
    public Page<Exemplar> listarAtivosPorLivroPaginado(
            Long livroId,
            String termo,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return exemplarRepository.buscarAtivosPorLivroPaginado(
                livroId,
                termoNormalizado,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Exemplar> listarInativosPorLivro(Long livroId) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.findByLivroIdAndAtivoFalse(livroId);
    }

    @Transactional(readOnly = true)
    public List<Exemplar> listarDisponiveisPorLivro(Long livroId) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.findDisponiveisPorLivro(
                livroId,
                SituacaoEmprestimo.ATIVO
        );
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> listarDisponiveisPorLivroPaginado(
            Long livroId,
            String termo,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return exemplarRepository.buscarDisponiveisPorLivroPaginado(
                livroId,
                SituacaoEmprestimo.ATIVO,
                termoNormalizado,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<ExemplarResumo> listarTodosDisponiveis() {
        return exemplarRepository.findTodosDisponiveis(SituacaoEmprestimo.ATIVO);
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> listarTodosDisponiveisPaginado(Pageable pageable) {
        return exemplarRepository.findTodosDisponiveisPaginado(
                SituacaoEmprestimo.ATIVO,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> buscarTodosDisponiveisPaginado(
            String termo,
            Pageable pageable
    ) {
        return exemplarRepository.buscarTodosDisponiveisPaginado(
                SituacaoEmprestimo.ATIVO,
                termo,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<ExemplarResumo> listarResumoAtivosPorLivro(Long livroId) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.findResumoAtivosPorLivro(
                livroId,
                SituacaoEmprestimo.ATIVO
        );
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> listarResumoAtivosPorLivroPaginado(
            Long livroId,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.findResumoAtivosPorLivroPaginado(
                livroId,
                SituacaoEmprestimo.ATIVO,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> buscarResumoAtivosPorLivroPaginado(
            Long livroId,
            String termo,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        return exemplarRepository.buscarResumoAtivosPorLivroPaginado(
                livroId,
                SituacaoEmprestimo.ATIVO,
                termo,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> listarInativosPorLivroPaginado(
            Long livroId,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        Page<Exemplar> pagina = exemplarRepository.findInativosPorLivroPaginado(
                livroId,
                pageable
        );
        List<ExemplarResumo> content = pagina.getContent().stream()
                .map(exemplar -> new ExemplarResumo(
                        exemplar.getId(),
                        exemplar.getLivro().getId(),
                        exemplar.getLivro().getNome(),
                        exemplar.getCodigoPatrimonio(),
                        false
                ))
                .toList();

        return new PageImpl<>(content, pageable, pagina.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Page<ExemplarResumo> buscarInativosPorLivroPaginado(
            Long livroId,
            String termo,
            Pageable pageable
    ) {
        if (!livrosRepository.existsById(livroId)) {
            throw new EntityNotFoundException("Livro não encontrado");
        }

        Page<Exemplar> pagina =
                exemplarRepository.buscarInativosPorLivroPaginado(
                        livroId,
                        termo,
                        pageable
                );
        List<ExemplarResumo> content = pagina.getContent().stream()
                .map(exemplar -> new ExemplarResumo(
                        exemplar.getId(),
                        exemplar.getLivro().getId(),
                        exemplar.getLivro().getNome(),
                        exemplar.getCodigoPatrimonio(),
                        false
                ))
                .toList();

        return new PageImpl<>(content, pageable, pagina.getTotalElements());
    }

    @Transactional
    public boolean desativar(Long livroId, Long exemplarId) {
        Exemplar exemplar = exemplarRepository.buscarPorIdComBloqueio(exemplarId)
                .orElse(null);

        if (exemplar == null) {
            return false;
        }

        if (!exemplar.getLivro().getId().equals(livroId)) {
            return false;
        }

        if (emprestimoRepository.existsByExemplarIdAndSituacao(
                exemplarId,
                SituacaoEmprestimo.ATIVO
        )) {
            throw new IllegalStateException("Não é possível desativar um exemplar emprestado");
        }

        exemplar.setAtivo(false);
        exemplarRepository.save(exemplar);
        return true;
    }

    @Transactional
    public boolean ativar(Long livroId, Long exemplarId) {
        Exemplar exemplar = exemplarRepository.findById(exemplarId)
                .orElse(null);

        if (exemplar == null) {
            return false;
        }

        if (!exemplar.getLivro().getId().equals(livroId)) {
            return false;
        }

        if (emprestimoRepository.existsByExemplarIdAndSituacao(
                exemplarId,
                SituacaoEmprestimo.ATIVO
        )) {
            throw new IllegalStateException("Não é possível reativar um exemplar emprestado");
        }

        if (!exemplar.getLivro().isAtivo()) {
            throw new IllegalStateException("Não é possível reativar um exemplar de um livro inativo");
        }

        exemplar.setAtivo(true);
        exemplarRepository.save(exemplar);
        return true;
    }
}