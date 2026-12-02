package com.example.cadastro.dto;

import com.example.cadastro.entities.Usuario;
import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaUsuariosResposta(
        List<UsuarioResumo> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static PaginaUsuariosResposta de(Page<Usuario> pagina) {
        return new PaginaUsuariosResposta(
                pagina.map(UsuarioResumo::de).getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast()
        );
    }
}