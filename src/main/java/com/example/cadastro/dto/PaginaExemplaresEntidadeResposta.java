package com.example.cadastro.dto;

import com.example.cadastro.entities.Exemplar;
import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaExemplaresEntidadeResposta(
        List<Exemplar> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static PaginaExemplaresEntidadeResposta de(Page<Exemplar> pagina) {
        return new PaginaExemplaresEntidadeResposta(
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
