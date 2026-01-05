package com.farmacia.service;

import com.farmacia.dto.ItemVendaRequestDTO;
import com.farmacia.dto.ItemVendaResponseDTO;
import com.farmacia.dto.VendaRequestDTO;
import com.farmacia.dto.VendaResponseDTO;
import com.farmacia.entity.Cliente;
import com.farmacia.entity.ItemVenda;
import com.farmacia.entity.Medicamento;
import com.farmacia.entity.Venda;
import com.farmacia.exception.BusinessException;
import com.farmacia.repository.MedicamentoRepository;
import com.farmacia.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private MedicamentoService medicamentoService;

    @Autowired
    private EstoqueService estoqueService;

    public VendaResponseDTO criar(VendaRequestDTO dto) {
        // Validar cliente
        Cliente cliente = clienteService.buscarClienteEntity(dto.getClienteId());

        // Validar que venda deve conter pelo menos um item
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new BusinessException("Venda deve conter pelo menos um item");
        }

        Venda venda = new Venda();
        venda.setCliente(cliente);

        // Processar itens e atualizar estoque
        BigDecimal valorTotal = BigDecimal.ZERO;
        for (ItemVendaRequestDTO itemDTO : dto.getItens()) {
            // Buscar medicamento
            Medicamento medicamento = medicamentoService.buscarMedicamentoEntity(itemDTO.getMedicamentoId());

            // Validar que medicamento não está vencido
            if (medicamento.getDataValidade().isBefore(LocalDate.now())) {
                throw new BusinessException("Medicamento '" + medicamento.getNome() + "' está vencido");
            }

            // Validar estoque suficiente usando a tabela estoque
            com.farmacia.entity.Estoque estoque = estoqueService.buscarEstoquePorMedicamento(itemDTO.getMedicamentoId());
            if (itemDTO.getQuantidade() > estoque.getQuantidadeAtual()) {
                throw new BusinessException("Estoque insuficiente para medicamento '" + medicamento.getNome() + 
                        "'. Disponível: " + estoque.getQuantidadeAtual() + ", Solicitado: " + itemDTO.getQuantidade());
            }

            // O preço unitário não pode ser diferente do preço atual do medicamento
            BigDecimal precoUnitario = medicamento.getPreco();

            // Criar item
            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setMedicamento(medicamento);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(precoUnitario);

            if (venda.getItens() == null) {
                venda.setItens(new java.util.ArrayList<>());
            }
            venda.getItens().add(item);

            // Calcular subtotal
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));
            valorTotal = valorTotal.add(subtotal);
        }

        venda.setValorTotal(valorTotal);
        venda = vendaRepository.save(venda);

        // Atualizar estoque após salvar a venda
        for (ItemVendaRequestDTO itemDTO : dto.getItens()) {
            estoqueService.diminuirEstoque(itemDTO.getMedicamentoId(), itemDTO.getQuantidade());
        }

        return toResponseDTO(venda);
    }

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> listar() {
        return vendaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO buscarPorId(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Venda não encontrada com id: " + id));
        return toResponseDTO(venda);
    }

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> buscarPorCliente(Long clienteId) {
        return vendaRepository.findByClienteIdOrderByDataVendaDesc(clienteId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private VendaResponseDTO toResponseDTO(Venda venda) {
        VendaResponseDTO dto = new VendaResponseDTO();
        dto.setId(venda.getId());
        dto.setClienteId(venda.getCliente().getId());
        dto.setClienteNome(venda.getCliente().getNome());
        dto.setClienteCpf(venda.getCliente().getCpf());
        dto.setValorTotal(venda.getValorTotal());
        dto.setDataVenda(venda.getDataVenda());

        if (venda.getItens() != null) {
            dto.setItens(venda.getItens().stream()
                    .map(item -> {
                        ItemVendaResponseDTO itemDTO = new ItemVendaResponseDTO();
                        itemDTO.setId(item.getId());
                        itemDTO.setMedicamentoId(item.getMedicamento().getId());
                        itemDTO.setMedicamentoNome(item.getMedicamento().getNome());
                        itemDTO.setQuantidade(item.getQuantidade());
                        itemDTO.setPrecoUnitario(item.getPrecoUnitario());
                        itemDTO.setSubtotal(item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())));
                        return itemDTO;
                    })
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}

