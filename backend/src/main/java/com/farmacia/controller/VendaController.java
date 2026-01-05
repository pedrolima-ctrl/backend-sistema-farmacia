package com.farmacia.controller;

import com.farmacia.dto.VendaRequestDTO;
import com.farmacia.dto.VendaResponseDTO;
import com.farmacia.service.VendaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendas")
@Tag(name = "Vendas", description = "Endpoints para gerenciamento de vendas")
public class VendaController {

    @Autowired
    private VendaService vendaService;

    @PostMapping
    @Operation(summary = "Criar venda", description = "Cria uma nova venda com itens")
    public ResponseEntity<VendaResponseDTO> criar(@Valid @RequestBody VendaRequestDTO dto) {
        VendaResponseDTO response = vendaService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar vendas", description = "Lista todas as vendas")
    public ResponseEntity<List<VendaResponseDTO>> listar() {
        List<VendaResponseDTO> response = vendaService.listar();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar venda por ID", description = "Busca uma venda específica pelo ID")
    public ResponseEntity<VendaResponseDTO> buscarPorId(@PathVariable Long id) {
        VendaResponseDTO response = vendaService.buscarPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Buscar vendas por cliente", description = "Busca todas as vendas de um cliente específico")
    public ResponseEntity<List<VendaResponseDTO>> buscarPorCliente(@PathVariable Long clienteId) {
        List<VendaResponseDTO> response = vendaService.buscarPorCliente(clienteId);
        return ResponseEntity.ok(response);
    }
}

