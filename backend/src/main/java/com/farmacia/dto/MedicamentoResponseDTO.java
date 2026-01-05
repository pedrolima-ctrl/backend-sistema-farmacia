package com.farmacia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicamentoResponseDTO {

    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Integer quantidadeEstoque;
    private LocalDate dataValidade;
    private Boolean ativo;
    private Long categoriaId;
    private String categoriaNome;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}

