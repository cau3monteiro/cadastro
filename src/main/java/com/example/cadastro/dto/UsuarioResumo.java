package com.example.cadastro.dto;

import com.example.cadastro.entities.Usuario;

public record UsuarioResumo(Long id, String nome, String email, boolean ativo) {
    public static UsuarioResumo de(Usuario usuario) {
        return new UsuarioResumo(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.isAtivo()
        );
    }
}