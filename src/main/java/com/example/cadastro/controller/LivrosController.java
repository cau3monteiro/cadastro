package com.example.cadastro.controller;

import com.example.cadastro.dto.PaginaLivrosResposta;
import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.service.LivrosService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/livros")
public class LivrosController {
    private final LivrosService livrosService;

    public LivrosController(LivrosService livrosService) {
        this.livrosService = livrosService;
    }

    @GetMapping
    public List<LivrosModel> listar() {
        return livrosService.listar();
    }

    @GetMapping("/disponiveis")
    public List<LivrosModel> listarDisponiveis() {
        return livrosService.listarDisponiveis();
    }

    @GetMapping("/inativos")
    public List<LivrosModel> listarInativos() {
        return livrosService.listarInativos();
    }

    @GetMapping("/pagina")
    public PaginaLivrosResposta listarPaginado(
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
            return PaginaLivrosResposta.de(
                    livrosService.listarPaginado(ativo, pageable)
            );
        }

        return PaginaLivrosResposta.de(
                livrosService.buscarPaginado(ativo, termo, pageable)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivrosModel cadastrar(@Valid @RequestBody LivrosModel livro) {
        return livrosService.cadastrar(livro);
    }

    @PatchMapping("/{livroId}/desativacao")
    public ResponseEntity<Void> desativar(@PathVariable Long livroId) {
        if (!livrosService.desativar(livroId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{livroId}/ativacao")
    public ResponseEntity<Void> ativar(@PathVariable Long livroId) {
        if (!livrosService.ativar(livroId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{livroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable long livroId) {
        livrosService.excluir(livroId);
    }
}