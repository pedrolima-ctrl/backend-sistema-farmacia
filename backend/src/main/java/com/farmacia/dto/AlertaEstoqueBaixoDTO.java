package com.farmacia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaEstoqueBaixoDTO {

    private Long medicamentoId;
    private String medicamentoNome;
    private Integer quantidadeEstoque;
    private Integer limiteMinimo;
}

