package com.farmacia.controller;

import com.farmacia.dto.MedicamentoRequestDTO;
import com.farmacia.dto.MedicamentoResponseDTO;
import com.farmacia.service.MedicamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/medicamentos")
@Tag(name = "Medicamentos", description = "Endpoints para gerenciamento de medicamentos")
public class MedicamentoController {

    @Autowired
    private MedicamentoService medicamentoService;

    @PostMapping
    @Operation(summary = "Criar medicamento", description = "Cria um novo medicamento")
    public ResponseEntity<MedicamentoResponseDTO> criar(@Valid @RequestBody MedicamentoRequestDTO dto) {
        MedicamentoResponseDTO response = medicamentoService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar medicamento", description = "Atualiza um medicamento existente")
    public ResponseEntity<MedicamentoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MedicamentoRequestDTO dto) {
        MedicamentoResponseDTO response = medicamentoService.atualizar(id, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar medicamentos", description = "Lista todos os medicamentos")
    public ResponseEntity<List<MedicamentoResponseDTO>> listar() {
        List<MedicamentoResponseDTO> response = medicamentoService.listar();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar medicamento por ID", description = "Busca um medicamento específico pelo ID")
    public ResponseEntity<MedicamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        MedicamentoResponseDTO response = medicamentoService.buscarPorId(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir medicamento", description = "Exclui logicamente um medicamento")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        medicamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status do medicamento", description = "Atualiza o status ativo/inativo de um medicamento")
    public ResponseEntity<MedicamentoResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        Boolean ativo = request.get("ativo");
        MedicamentoResponseDTO response = medicamentoService.atualizarStatus(id, ativo);
        return ResponseEntity.ok(response);
    }
}

