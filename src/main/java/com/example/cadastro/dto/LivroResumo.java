package com.example.cadastro.dto;

import com.example.cadastro.entities.LivrosModel;

public record LivroResumo(Long id, String nome, boolean ativo) {
    public static LivroResumo de(LivrosModel livro) {
        return new LivroResumo(livro.getId(), livro.getNome(), livro.isAtivo());
    }
}