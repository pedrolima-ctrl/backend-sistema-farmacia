package com.farmacia.controller;

import com.farmacia.dto.AlertaEstoqueBaixoDTO;
import com.farmacia.dto.AlertaValidadeProximaDTO;
import com.farmacia.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alertas")
@Tag(name = "Alertas", description = "Endpoints para consulta de alertas")
public class AlertaController {

    @Autowired
    private AlertaService alertaService;

    @GetMapping("/estoque-baixo")
    @Operation(summary = "Buscar medicamentos com estoque baixo", description = "Retorna medicamentos com estoque abaixo do limite configurado")
    public ResponseEntity<List<AlertaEstoqueBaixoDTO>> buscarEstoqueBaixo() {
        List<AlertaEstoqueBaixoDTO> response = alertaService.buscarEstoqueBaixo();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validade-proxima")
    @Operation(summary = "Buscar medicamentos com validade próxima", description = "Retorna medicamentos que vencem nos próximos X dias")
    public ResponseEntity<List<AlertaValidadeProximaDTO>> buscarValidadeProxima() {
        List<AlertaValidadeProximaDTO> response = alertaService.buscarValidadeProxima();
        return ResponseEntity.ok(response);
    }
}

