package com.farmacia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoEstoqueResponseDTO {

    private Long id;
    private Long medicamentoId;
    private String medicamentoNome;
    private String tipo;
    private Integer quantidade;
    private LocalDateTime dataMovimentacao;
    private String observacao;
}

