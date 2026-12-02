package com.example.cadastro.dto;

import com.example.cadastro.entities.LivrosModel;
import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaLivrosResposta(
        List<LivroResumo> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static PaginaLivrosResposta de(Page<LivrosModel> pagina) {
        return new PaginaLivrosResposta(
                pagina.map(LivroResumo::de).getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast()
        );
    }
}