package com.farmacia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendaResponseDTO {

    private Long id;
    private Long clienteId;
    private String clienteNome;
    private String clienteCpf;
    private List<ItemVendaResponseDTO> itens;
    private BigDecimal valorTotal;
    private LocalDateTime dataVenda;
}

