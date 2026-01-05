package com.farmacia.controller;

import com.farmacia.dto.EstoqueEntradaDTO;
import com.farmacia.dto.EstoqueSaidaDTO;
import com.farmacia.dto.MovimentacaoEstoqueResponseDTO;
import com.farmacia.service.EstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estoque")
@Tag(name = "Estoque", description = "Endpoints para gerenciamento de estoque")
public class EstoqueController {

    @Autowired
    private EstoqueService estoqueService;

    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada de estoque", description = "Registra uma entrada de estoque (aumenta quantidade)")
    public ResponseEntity<MovimentacaoEstoqueResponseDTO> entrada(@Valid @RequestBody EstoqueEntradaDTO dto) {
        MovimentacaoEstoqueResponseDTO response = estoqueService.entrada(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/saida")
    @Operation(summary = "Registrar saída de estoque", description = "Registra uma saída de estoque (diminui quantidade)")
    public ResponseEntity<MovimentacaoEstoqueResponseDTO> saida(@Valid @RequestBody EstoqueSaidaDTO dto) {
        MovimentacaoEstoqueResponseDTO response = estoqueService.saida(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{medicamentoId}")
    @Operation(summary = "Buscar movimentações de estoque", description = "Busca todas as movimentações de estoque de um medicamento")
    public ResponseEntity<List<MovimentacaoEstoqueResponseDTO>> buscarMovimentacoes(@PathVariable Long medicamentoId) {
        List<MovimentacaoEstoqueResponseDTO> response = estoqueService.buscarMovimentacoesPorMedicamento(medicamentoId);
        return ResponseEntity.ok(response);
    }
}

