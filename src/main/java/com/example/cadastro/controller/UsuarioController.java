package com.example.cadastro.controller;

import com.example.cadastro.dto.ResumoMultasUsuario;
import com.example.cadastro.dto.PaginaPagamentosResposta;
import com.example.cadastro.dto.PaginaUsuariosResposta;
import com.example.cadastro.dto.PagamentoMultaResumo;
import com.example.cadastro.entities.PagamentoMulta;
import com.example.cadastro.entities.Usuario;
import com.example.cadastro.service.PagamentoMultaService;
import com.example.cadastro.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PagamentoMultaService pagamentoMultaService;


    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/inativos")
    public List<Usuario> listarInativos() {
        return usuarioService.listarInativos();
    }

    @GetMapping("/pagina")
    public PaginaUsuariosResposta listarPaginado(
            @RequestParam boolean ativo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
            );
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );
        String termo = q.trim();

        if (termo.isEmpty()) {
            return PaginaUsuariosResposta.de(
                    usuarioService.listarPaginado(ativo, pageable)
            );
        }

        return PaginaUsuariosResposta.de(
                usuarioService.buscarPaginado(ativo, termo, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarporId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Usuario> criar(@Valid @RequestBody Usuario usuario) {
        Usuario usuarioCriado = usuarioService.criar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizar(@PathVariable Long id, @Valid @RequestBody Usuario dadosRecebidos) {
        return usuarioService.atualizar(id, dadosRecebidos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        if (!usuarioService.desativar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativacao")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        if (!usuarioService.ativar(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{usuarioId}/multas/saldo-pendente")
    public BigDecimal consultarSaldoMultasPendentesPorUsuario(@PathVariable Long usuarioId) {
        return pagamentoMultaService.calcularSaldoMultasPendentesPorUsuario(usuarioId);
    }

    @GetMapping("/{usuarioId}/multas/resumo")
    public ResumoMultasUsuario consultarResumoMultasPendentesPorUsuario(
            @PathVariable Long usuarioId
    ) {
        return pagamentoMultaService.consultarResumoMultasPendentesPorUsuario(usuarioId);
    }

    @GetMapping("/{usuarioId}/pagamentos")
    public List<PagamentoMulta> listarPagamentosPorUsuario(@PathVariable Long usuarioId) {
        return pagamentoMultaService.listarPagamentosPorUsuario(usuarioId);
    }

    @GetMapping("/{usuarioId}/pagamentos/pagina")
    public PaginaPagamentosResposta listarPagamentosPorUsuarioPaginados(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
            );
        }

        return PaginaPagamentosResposta.de(
                pagamentoMultaService.listarResumoPagamentosPorUsuario(
                        usuarioId,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.ASC, "dataPagamento")
                                        .and(Sort.by(Sort.Direction.ASC, "id"))
                        )
                )
        );
    }

    @GetMapping("/{usuarioId}/pagamentos/historico")
    public PaginaPagamentosResposta listarHistoricoPagamentosPorUsuario(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFim
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
            );
        }
        if (dataInicio != null && dataFim != null &&
            dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "dataPagamento")
                        .and(Sort.by(Sort.Direction.ASC, "id"))
        );
        String termo = q.trim();

        Page<PagamentoMultaResumo> pagina =
                pagamentoMultaService.listarResumoPagamentosPorUsuario(
                        usuarioId,
                        termo.isEmpty() ? null : termo,
                        dataInicio,
                        dataFim,
                        pageable
                );

        return PaginaPagamentosResposta.de(pagina);
    }
}