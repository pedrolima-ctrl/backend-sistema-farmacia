package com.farmacia.service;

import com.farmacia.dto.AlertaEstoqueBaixoDTO;
import com.farmacia.dto.AlertaValidadeProximaDTO;
import com.farmacia.entity.Estoque;
import com.farmacia.entity.Medicamento;
import com.farmacia.repository.EstoqueRepository;
import com.farmacia.repository.MedicamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AlertaService {

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    @Value("${farmacia.estoque.limite-baixo:10}")
    private Integer limiteEstoqueBaixo;

    @Value("${farmacia.validade.dias-alerta:30}")
    private Integer diasAlertaValidade;

    public List<AlertaEstoqueBaixoDTO> buscarEstoqueBaixo() {
        // Buscar da tabela estoque, considerando apenas medicamentos ativos
        List<Estoque> estoquesBaixos = estoqueRepository.findEstoqueBaixo(limiteEstoqueBaixo);

        return estoquesBaixos.stream()
                .map(estoque -> {
                    AlertaEstoqueBaixoDTO dto = new AlertaEstoqueBaixoDTO();
                    dto.setMedicamentoId(estoque.getMedicamento().getId());
                    dto.setMedicamentoNome(estoque.getMedicamento().getNome());
                    dto.setQuantidadeEstoque(estoque.getQuantidadeAtual());
                    dto.setLimiteMinimo(limiteEstoqueBaixo);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<AlertaValidadeProximaDTO> buscarValidadeProxima() {
        LocalDate hoje = LocalDate.now();
        LocalDate dataLimite = hoje.plusDays(diasAlertaValidade);

        // Considerar apenas medicamentos ativos
        List<Medicamento> medicamentos = medicamentoRepository.findMedicamentosComValidadeProxima(hoje, dataLimite);

        return medicamentos.stream()
                .map(medicamento -> {
                    AlertaValidadeProximaDTO dto = new AlertaValidadeProximaDTO();
                    dto.setMedicamentoId(medicamento.getId());
                    dto.setMedicamentoNome(medicamento.getNome());
                    dto.setDataValidade(medicamento.getDataValidade());
                    dto.setDiasParaVencimento((int) java.time.temporal.ChronoUnit.DAYS.between(hoje, medicamento.getDataValidade()));
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
