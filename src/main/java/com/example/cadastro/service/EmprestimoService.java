package com.example.cadastro.service;

import com.example.cadastro.entities.Emprestimo;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.entities.SituacaoEmprestimo;
import com.example.cadastro.entities.Usuario;
import com.example.cadastro.repository.EmprestimoRepository;
import com.example.cadastro.repository.ExemplarRepository;
import com.example.cadastro.repository.LivrosRepository;
import com.example.cadastro.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final ExemplarRepository exemplarRepository;
    private final LivrosRepository livrosRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            ExemplarRepository exemplarRepository,
            LivrosRepository livrosRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.emprestimoRepository = emprestimoRepository;
        this.exemplarRepository = exemplarRepository;
        this.livrosRepository = livrosRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listar() {
        return emprestimoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarHistorico(
            Long usuarioId,
            SituacaoEmprestimo situacao,
            Pageable pageable
    ) {
        return emprestimoRepository.buscarHistorico(
                usuarioId,
                situacao,
                null,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarHistorico(
            Long usuarioId,
            SituacaoEmprestimo situacao,
            String termo,
            Pageable pageable
    ) {
        String termoNormalizado = termo == null || termo.isBlank()
                ? null
                : termo.trim();
        return emprestimoRepository.buscarHistorico(
                usuarioId,
                situacao,
                termoNormalizado,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarHistorico(
            Long usuarioId,
            SituacaoEmprestimo situacao,
            String termo,
            LocalDate dataInicio,
            LocalDate dataFim,
            Pageable pageable
    ) {
        String termoNormalizado = termo == null || termo.isBlank()
                ? null
                : termo.trim();
        return emprestimoRepository.buscarHistorico(
                usuarioId,
                situacao,
                termoNormalizado,
                dataInicio,
                dataFim,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarAtivos() {
        return emprestimoRepository.findBySituacao(SituacaoEmprestimo.ATIVO);
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtivos(Pageable pageable) {
        return emprestimoRepository.findBySituacao(SituacaoEmprestimo.ATIVO, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtivos(String termo, Pageable pageable) {
        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtivos(
                SituacaoEmprestimo.ATIVO,
                termoNormalizado,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtivos(
            String termo,
            LocalDate dataInicio,
            LocalDate dataFim,
            Pageable pageable
    ) {
        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtivos(
                SituacaoEmprestimo.ATIVO,
                termoNormalizado,
                dataInicio,
                dataFim,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.findAtrasados(
                SituacaoEmprestimo.ATIVO,
                LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtrasados(Pageable pageable) {
        return emprestimoRepository.findBySituacaoAndDataPrevistaDevolucaoBefore(
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtrasados(
            String termo,
            Pageable pageable
    ) {
        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtrasados(
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                termoNormalizado,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarAtrasados(
            String termo,
            LocalDate dataPrevistaInicio,
            LocalDate dataPrevistaFim,
            Pageable pageable
    ) {
        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtrasados(
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                termoNormalizado,
                dataPrevistaInicio,
                dataPrevistaFim,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        return emprestimoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarPorUsuario(Long usuarioId, Pageable pageable) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        return emprestimoRepository.findByUsuarioId(usuarioId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarPorUsuario(
            Long usuarioId,
            String termo,
            Pageable pageable
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarPorUsuario(
                usuarioId,
                termoNormalizado,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarPorUsuario(
            Long usuarioId,
            String termo,
            LocalDate dataInicio,
            LocalDate dataFim,
            Pageable pageable
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarPorUsuario(
                usuarioId,
                termoNormalizado,
                dataInicio,
                dataFim,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> emprestimosAtrasadosPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        return emprestimoRepository.findEmprestimosAtrasadosPorUsuario(
                usuarioId,
                SituacaoEmprestimo.ATIVO,
                LocalDate.now()
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarEmprestimosAtrasadosPorUsuario(
            Long usuarioId,
            Pageable pageable
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        return emprestimoRepository.findByUsuarioIdAndSituacaoAndDataPrevistaDevolucaoBefore(
                usuarioId,
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarEmprestimosAtrasadosPorUsuario(
            Long usuarioId,
            String termo,
            Pageable pageable
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtrasadosPorUsuario(
                usuarioId,
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                termoNormalizado,
                null,
                null,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarEmprestimosAtrasadosPorUsuario(
            Long usuarioId,
            String termo,
            LocalDate dataPrevistaInicio,
            LocalDate dataPrevistaFim,
            Pageable pageable
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        String termoNormalizado =
                termo == null || termo.isBlank() ? null : termo.trim();
        return emprestimoRepository.buscarAtrasadosPorUsuario(
                usuarioId,
                SituacaoEmprestimo.ATIVO,
                LocalDate.now(),
                termoNormalizado,
                dataPrevistaInicio,
                dataPrevistaFim,
                pageable
        );
    }

    @Transactional
    public Emprestimo emprestar(Long exemplarId, Long usuarioId) {
        Exemplar exemplar = exemplarRepository.buscarPorIdComBloqueio(exemplarId)
                .orElseThrow(() -> new EntityNotFoundException("Exemplar não encontrado"));

        var livro = livrosRepository.buscarPorIdComBloqueio(exemplar.getLivro().getId())
                .orElseThrow(() -> new EntityNotFoundException("Livro não encontrado"));

        if (!exemplar.isAtivo() || !livro.isAtivo()) {
            throw new IllegalStateException("O exemplar ou o título está inativo");
        }

        boolean emprestimoAtivoExiste = emprestimoRepository.existsByExemplarIdAndSituacao(exemplarId, SituacaoEmprestimo.ATIVO);
        if (emprestimoAtivoExiste) {
            throw new IllegalStateException("Este exemplar já está emprestado");
        }

        Usuario usuario = usuarioRepository.buscarPorIdComBloqueio(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));

        if (!usuario.isAtivo()) {
            throw new IllegalStateException("Não é possível emprestar para um usuário inativo");
        }

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.iniciar(exemplar, usuario, LocalDate.now());

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo renovar(Long emprestimoId) {
        Emprestimo emprestimoAtual = emprestimoRepository.buscarPorIdComBloqueio(emprestimoId)
                .orElseThrow(() -> new EntityNotFoundException("Empréstimo não encontrado"));

        if (!emprestimoAtual.getUsuario().isAtivo()) {
            throw new IllegalStateException("Não é possível renovar para um usuário inativo");
        }

        LocalDate dataRenovacao = LocalDate.now();

        emprestimoAtual.registrarRenovacao(dataRenovacao);
        emprestimoRepository.save(emprestimoAtual);

        Emprestimo novoEmprestimo = new Emprestimo();
        novoEmprestimo.iniciar(
                emprestimoAtual.getExemplar(),
                emprestimoAtual.getUsuario(),
                dataRenovacao
        );

        return emprestimoRepository.save(novoEmprestimo);
    }

    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.buscarPorIdComBloqueio(emprestimoId)
                .orElseThrow(() -> new EntityNotFoundException("Empréstimo não encontrado"));

        emprestimo.registrarDevolucao(LocalDate.now());

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularMultaTotalPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }

        LocalDate hoje = LocalDate.now();
        return emprestimoRepository.buscarDatasMultaPorUsuario(usuarioId).stream()
                .map(datas -> Emprestimo.calcularMulta(
                        datas.getDataPrevistaDevolucao(),
                        datas.getDataDevolucao(),
                        datas.getDataEncerramento(),
                        hoje
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
