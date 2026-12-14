package com.example.cadastro.controller;

import com.example.cadastro.dto.ExemplarResumo;
import com.example.cadastro.dto.PaginaExemplaresResposta;
import com.example.cadastro.dto.PaginaExemplaresEntidadeResposta;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.service.ExemplarService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/livros")
public class ExemplarController {

    private final ExemplarService exemplarService;

    public ExemplarController(ExemplarService exemplarService) {
        this.exemplarService = exemplarService;
    }

    @PostMapping("/{livroId}/exemplares")
    @ResponseStatus(HttpStatus.CREATED)
    public Exemplar cadastrar(@PathVariable Long livroId, @RequestParam String codigoPatrimonio) {
        return exemplarService.cadastrar(livroId, codigoPatrimonio);
    }

    @GetMapping("/{livroId}/exemplares/ativos")
    public List<Exemplar> listarExemplaresAtivos(@PathVariable Long livroId) {
        return exemplarService.listarAtivosPorLivro(livroId);
    }

    @GetMapping("/{livroId}/exemplares/ativos/pagina")
    public PaginaExemplaresEntidadeResposta listarExemplaresAtivosPaginados(
            @PathVariable Long livroId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        validarPaginacao(page, size);
        return PaginaExemplaresEntidadeResposta.de(
                exemplarService.listarAtivosPorLivroPaginado(
                        livroId,
                        q,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.ASC, "id")
                        )
                )
        );
    }

    @GetMapping("/{livroId}/exemplares/inativos")
    public List<Exemplar> listarExemplaresInativos(@PathVariable Long livroId) {
        return exemplarService.listarInativosPorLivro(livroId);
    }

    @GetMapping("/{livroId}/exemplares/disponiveis")
    public List<Exemplar> listarExemplaresDisponiveis(@PathVariable Long livroId) {
        return exemplarService.listarDisponiveisPorLivro(livroId);
    }

    @GetMapping("/{livroId}/exemplares/disponiveis/pagina")
    public PaginaExemplaresResposta listarExemplaresDisponiveisPaginados(
            @PathVariable Long livroId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        validarPaginacao(page, size);
        return PaginaExemplaresResposta.de(
                exemplarService.listarDisponiveisPorLivroPaginado(
                        livroId,
                        q,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.ASC, "id")
                        )
                )
        );
    }

    @GetMapping("/exemplares/disponiveis")
    public List<ExemplarResumo> listarTodosExemplaresDisponiveis() {
        return exemplarService.listarTodosDisponiveis();
    }

    @GetMapping("/exemplares/disponiveis/pagina")
    public PaginaExemplaresResposta listarTodosExemplaresDisponiveisPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        validarPaginacao(page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.unsorted());
        String termo = q.trim();

        if (termo.isEmpty()) {
            return PaginaExemplaresResposta.de(
                    exemplarService.listarTodosDisponiveisPaginado(pageable)
            );
        }

        return PaginaExemplaresResposta.de(
                exemplarService.buscarTodosDisponiveisPaginado(termo, pageable)
        );
    }

    @GetMapping("/{livroId}/exemplares/resumo")
    public List<ExemplarResumo> listarResumoExemplaresAtivos(@PathVariable Long livroId) {
        return exemplarService.listarResumoAtivosPorLivro(livroId);
    }

    @GetMapping("/{livroId}/exemplares/resumo/pagina")
    public PaginaExemplaresResposta listarResumoExemplaresAtivosPaginado(
            @PathVariable Long livroId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        validarPaginacao(page, size);
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );
        String termo = q.trim();

        if (termo.isEmpty()) {
            return PaginaExemplaresResposta.de(
                    exemplarService.listarResumoAtivosPorLivroPaginado(
                            livroId,
                            pageable
                    )
            );
        }

        return PaginaExemplaresResposta.de(
                exemplarService.buscarResumoAtivosPorLivroPaginado(
                        livroId,
                        termo,
                        pageable
                )
        );
    }

    @GetMapping("/{livroId}/exemplares/inativos/pagina")
    public PaginaExemplaresResposta listarExemplaresInativosPaginados(
            @PathVariable Long livroId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String q
    ) {
        validarPaginacao(page, size);
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );
        String termo = q.trim();

        if (termo.isEmpty()) {
            return PaginaExemplaresResposta.de(
                    exemplarService.listarInativosPorLivroPaginado(
                            livroId,
                            pageable
                    )
            );
        }

        return PaginaExemplaresResposta.de(
                exemplarService.buscarInativosPorLivroPaginado(
                        livroId,
                        termo,
                        pageable
                )
        );
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
            );
        }
    }

    @PatchMapping("/{livroId}/exemplares/{exemplarId}/desativacao")
    public ResponseEntity<Void> desativar(
            @PathVariable Long livroId,
            @PathVariable Long exemplarId
    ) {
        if (!exemplarService.desativar(livroId, exemplarId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{livroId}/exemplares/{exemplarId}/ativacao")
    public ResponseEntity<Void> ativar(
            @PathVariable Long livroId,
            @PathVariable Long exemplarId
    ) {
        if (!exemplarService.ativar(livroId, exemplarId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
