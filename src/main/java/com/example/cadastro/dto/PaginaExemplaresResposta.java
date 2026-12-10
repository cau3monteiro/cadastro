package com.example.cadastro.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaExemplaresResposta(
        List<ExemplarResumo> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static PaginaExemplaresResposta de(Page<ExemplarResumo> pagina) {
        return new PaginaExemplaresResposta(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast()
        );
    }
}
