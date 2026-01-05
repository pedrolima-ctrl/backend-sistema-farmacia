package com.farmacia.service;

import com.farmacia.dto.CategoriaRequestDTO;
import com.farmacia.dto.CategoriaResponseDTO;
import com.farmacia.entity.Categoria;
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
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        if (categoriaRepository.existsByNome(dto.getNome())) {
            throw new BusinessException("Categoria com nome '" + dto.getNome() + "' já existe");
        }

        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome());
        categoria = categoriaRepository.save(categoria);

        return toResponseDTO(categoria);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listar() {
        return categoriaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + id));
        return toResponseDTO(categoria);
    }

    public void deletar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + id));

        // Não permitir exclusão de categoria vinculada a medicamentos
        if (medicamentoRepository.existsById(id)) {
            long count = medicamentoRepository.findAll().stream()
                    .filter(m -> m.getCategoria() != null && m.getCategoria().getId().equals(id))
                    .count();
            if (count > 0) {
                throw new BusinessException("Não é possível excluir categoria vinculada a medicamentos");
            }
        }

        categoriaRepository.delete(categoria);
    }

    private CategoriaResponseDTO toResponseDTO(Categoria categoria) {
        CategoriaResponseDTO dto = new CategoriaResponseDTO();
        dto.setId(categoria.getId());
        dto.setNome(categoria.getNome());
        dto.setDataCriacao(categoria.getDataCriacao());
        return dto;
    }
}

