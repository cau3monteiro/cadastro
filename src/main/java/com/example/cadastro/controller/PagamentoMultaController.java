package com.example.cadastro.controller;


import com.example.cadastro.dto.PaginaPagamentosResposta;
import com.example.cadastro.entities.PagamentoMulta;
import com.example.cadastro.service.PagamentoMultaService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/emprestimos/{emprestimoId}/pagamentos")
public class PagamentoMultaController {

    private final PagamentoMultaService pagamentoMultaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoMulta registrarPagamento(
            @PathVariable Long emprestimoId,
            @RequestParam BigDecimal valorPago,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataDePagamento
    ) {
        return pagamentoMultaService.registrarPagamento(emprestimoId, valorPago, dataDePagamento);
    }

    @GetMapping("/saldo")
    public BigDecimal consultarSaldoMulta(@PathVariable Long emprestimoId) {
        return pagamentoMultaService.saldoDaMulta(emprestimoId);
    }

    @GetMapping
    public List<PagamentoMulta> listarPagamentosPorEmprestimo(
            @PathVariable Long emprestimoId
    ) {
        return pagamentoMultaService.listarPagamentosPorEmprestimo(emprestimoId );
    }

    @GetMapping("/pagina")
    public PaginaPagamentosResposta listarPagamentosPorEmprestimoPaginados(
            @PathVariable Long emprestimoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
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

        return PaginaPagamentosResposta.de(
                pagamentoMultaService.listarResumoPagamentosPorEmprestimo(
                        emprestimoId,
                        dataInicio,
                        dataFim,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.ASC, "dataPagamento")
                                        .and(Sort.by(Sort.Direction.ASC, "id"))
                        )
                )
        );
    }

}
