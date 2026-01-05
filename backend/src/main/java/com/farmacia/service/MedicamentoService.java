package com.farmacia.service;

import com.farmacia.dto.MedicamentoRequestDTO;
import com.farmacia.dto.MedicamentoResponseDTO;
import com.farmacia.entity.Categoria;
import com.farmacia.entity.Medicamento;
import com.farmacia.exception.BusinessException;
import com.farmacia.exception.ResourceNotFoundException;
import com.farmacia.repository.CategoriaRepository;
import com.farmacia.repository.MedicamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MedicamentoService {

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private com.farmacia.repository.EstoqueRepository estoqueRepository;

    public MedicamentoResponseDTO criar(MedicamentoRequestDTO dto) {
        if (medicamentoRepository.existsByNome(dto.getNome())) {
            throw new BusinessException("Medicamento com nome '" + dto.getNome() + "' já existe");
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + dto.getCategoriaId()));

        Medicamento medicamento = new Medicamento();
        medicamento.setNome(dto.getNome());
        medicamento.setDescricao(dto.getDescricao());
        medicamento.setPreco(dto.getPreco());
        medicamento.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        medicamento.setDataValidade(dto.getDataValidade());
        medicamento.setAtivo(dto.getAtivo());
        medicamento.setCategoria(categoria);
        medicamento.setDeleted(false);

        medicamento = medicamentoRepository.save(medicamento);

        // Criar registro de estoque para o novo medicamento
        com.farmacia.entity.Estoque estoque = new com.farmacia.entity.Estoque();
        estoque.setMedicamento(medicamento);
        estoque.setQuantidadeAtual(dto.getQuantidadeEstoque());
        estoqueRepository.save(estoque);

        return toResponseDTO(medicamento);
    }

    public MedicamentoResponseDTO atualizar(Long id, MedicamentoRequestDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado com id: " + id));

        if (medicamento.getDeleted()) {
            throw new BusinessException("Não é possível atualizar medicamento excluído");
        }

        // Verificar se nome já existe em outro medicamento
        if (!medicamento.getNome().equals(dto.getNome()) && medicamentoRepository.existsByNome(dto.getNome())) {
            throw new BusinessException("Medicamento com nome '" + dto.getNome() + "' já existe");
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + dto.getCategoriaId()));

        medicamento.setNome(dto.getNome());
        medicamento.setDescricao(dto.getDescricao());
        medicamento.setPreco(dto.getPreco());
        medicamento.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        medicamento.setDataValidade(dto.getDataValidade());
        medicamento.setAtivo(dto.getAtivo());
        medicamento.setCategoria(categoria);

        medicamento = medicamentoRepository.save(medicamento);
        return toResponseDTO(medicamento);
    }

    @Transactional(readOnly = true)
    public List<MedicamentoResponseDTO> listar() {
        return medicamentoRepository.findAll().stream()
                .filter(m -> !m.getDeleted())
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MedicamentoResponseDTO buscarPorId(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado com id: " + id));

        if (medicamento.getDeleted()) {
            throw new ResourceNotFoundException("Medicamento não encontrado com id: " + id);
        }

        return toResponseDTO(medicamento);
    }

    public void deletar(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado com id: " + id));

        // Não permitir exclusão física se o medicamento já foi vendido
        if (medicamentoRepository.hasVendas(id)) {
            throw new BusinessException("Não é possível excluir medicamento que já foi vendido");
        }

        // Soft delete
        medicamento.setDeleted(true);
        medicamentoRepository.save(medicamento);
    }

    public MedicamentoResponseDTO atualizarStatus(Long id, Boolean ativo) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado com id: " + id));

        if (medicamento.getDeleted()) {
            throw new BusinessException("Não é possível atualizar status de medicamento excluído");
        }

        medicamento.setAtivo(ativo);
        medicamento = medicamentoRepository.save(medicamento);
        return toResponseDTO(medicamento);
    }

    private MedicamentoResponseDTO toResponseDTO(Medicamento medicamento) {
        MedicamentoResponseDTO dto = new MedicamentoResponseDTO();
        dto.setId(medicamento.getId());
        dto.setNome(medicamento.getNome());
        dto.setDescricao(medicamento.getDescricao());
        dto.setPreco(medicamento.getPreco());
        dto.setQuantidadeEstoque(medicamento.getQuantidadeEstoque());
        dto.setDataValidade(medicamento.getDataValidade());
        dto.setAtivo(medicamento.getAtivo());
        dto.setCategoriaId(medicamento.getCategoria().getId());
        dto.setCategoriaNome(medicamento.getCategoria().getNome());
        dto.setDataCriacao(medicamento.getDataCriacao());
        dto.setDataAtualizacao(medicamento.getDataAtualizacao());
        return dto;
    }

    @Transactional(readOnly = true)
    public Medicamento buscarMedicamentoEntity(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado com id: " + id));

        if (medicamento.getDeleted() || !medicamento.getAtivo()) {
            throw new BusinessException("Medicamento não disponível para venda");
        }

        return medicamento;
    }
}

