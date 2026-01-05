package com.farmacia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaValidadeProximaDTO {

    private Long medicamentoId;
    private String medicamentoNome;
    private LocalDate dataValidade;
    private Integer diasParaVencimento;
}

