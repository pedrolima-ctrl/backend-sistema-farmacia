package com.farmacia.service;

import com.farmacia.dto.EstoqueEntradaDTO;
import com.farmacia.dto.EstoqueSaidaDTO;
import com.farmacia.dto.MovimentacaoEstoqueResponseDTO;
import com.farmacia.entity.Estoque;
import com.farmacia.entity.Medicamento;
import com.farmacia.entity.MovimentacaoEstoque;
import com.farmacia.exception.BusinessException;
import com.farmacia.repository.EstoqueRepository;
import com.farmacia.repository.MedicamentoRepository;
import com.farmacia.repository.MovimentacaoEstoqueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EstoqueService {

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    public MovimentacaoEstoqueResponseDTO entrada(EstoqueEntradaDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(dto.getMedicamentoId())
                .orElseThrow(() -> new BusinessException("Medicamento não encontrado com id: " + dto.getMedicamentoId()));

        if (medicamento.getDeleted()) {
            throw new BusinessException("Não é possível movimentar estoque de medicamento excluído");
        }

        // Buscar ou criar registro de estoque
        Estoque estoque = estoqueRepository.findByMedicamentoId(medicamento.getId())
                .orElseGet(() -> {
                    Estoque novoEstoque = new Estoque();
                    novoEstoque.setMedicamento(medicamento);
                    novoEstoque.setQuantidadeAtual(0);
                    return estoqueRepository.save(novoEstoque);
                });

        // Entrada aumenta o estoque
        estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() + dto.getQuantidade());
        estoqueRepository.save(estoque);

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMedicamento(medicamento);
        movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.ENTRADA);
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setObservacao(dto.getObservacao());

        movimentacao = movimentacaoEstoqueRepository.save(movimentacao);
        return toResponseDTO(movimentacao);
    }

    public MovimentacaoEstoqueResponseDTO saida(EstoqueSaidaDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(dto.getMedicamentoId())
                .orElseThrow(() -> new BusinessException("Medicamento não encontrado com id: " + dto.getMedicamentoId()));

        if (medicamento.getDeleted()) {
            throw new BusinessException("Não é possível movimentar estoque de medicamento excluído");
        }

        // Buscar registro de estoque
        Estoque estoque = estoqueRepository.findByMedicamentoId(medicamento.getId())
                .orElseThrow(() -> new BusinessException("Estoque não encontrado para o medicamento"));

        // Não permitir saída com quantidade maior que o estoque disponível
        if (dto.getQuantidade() > estoque.getQuantidadeAtual()) {
            throw new BusinessException("Quantidade solicitada (" + dto.getQuantidade() + 
                    ") maior que estoque disponível (" + estoque.getQuantidadeAtual() + ")");
        }

        // Saída diminui o estoque
        estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() - dto.getQuantidade());
        estoqueRepository.save(estoque);

        // Registrar movimentação
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMedicamento(medicamento);
        movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.SAIDA);
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setObservacao(dto.getObservacao());

        movimentacao = movimentacaoEstoqueRepository.save(movimentacao);
        return toResponseDTO(movimentacao);
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoEstoqueResponseDTO> buscarMovimentacoesPorMedicamento(Long medicamentoId) {
        if (!medicamentoRepository.existsById(medicamentoId)) {
            throw new BusinessException("Medicamento não encontrado com id: " + medicamentoId);
        }

        return movimentacaoEstoqueRepository.findByMedicamentoIdOrderByDataMovimentacaoDesc(medicamentoId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Estoque buscarEstoquePorMedicamento(Long medicamentoId) {
        return estoqueRepository.findByMedicamentoId(medicamentoId)
                .orElseThrow(() -> new BusinessException("Estoque não encontrado para o medicamento com id: " + medicamentoId));
    }

    public void diminuirEstoque(Long medicamentoId, Integer quantidade) {
        Estoque estoque = estoqueRepository.findByMedicamentoId(medicamentoId)
                .orElseThrow(() -> new BusinessException("Estoque não encontrado para o medicamento"));

        if (quantidade > estoque.getQuantidadeAtual()) {
            throw new BusinessException("Estoque insuficiente. Disponível: " + estoque.getQuantidadeAtual() + ", Solicitado: " + quantidade);
        }

        estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() - quantidade);
        estoqueRepository.save(estoque);

        // Registrar movimentação de saída
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMedicamento(estoque.getMedicamento());
        movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.SAIDA);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setObservacao("Saída automática por venda");
        movimentacaoEstoqueRepository.save(movimentacao);
    }

    private MovimentacaoEstoqueResponseDTO toResponseDTO(MovimentacaoEstoque movimentacao) {
        MovimentacaoEstoqueResponseDTO dto = new MovimentacaoEstoqueResponseDTO();
        dto.setId(movimentacao.getId());
        dto.setMedicamentoId(movimentacao.getMedicamento().getId());
        dto.setMedicamentoNome(movimentacao.getMedicamento().getNome());
        dto.setTipo(movimentacao.getTipo().name());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setDataMovimentacao(movimentacao.getDataMovimentacao());
        dto.setObservacao(movimentacao.getObservacao());
        return dto;
    }
}
