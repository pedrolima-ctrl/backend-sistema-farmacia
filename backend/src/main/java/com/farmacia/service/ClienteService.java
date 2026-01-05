package com.farmacia.service;

import com.farmacia.dto.ClienteRequestDTO;
import com.farmacia.dto.ClienteResponseDTO;
import com.farmacia.entity.Cliente;
import com.farmacia.exception.BusinessException;
import com.farmacia.exception.ResourceNotFoundException;
import com.farmacia.repository.ClienteRepository;
import com.farmacia.util.CPFValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        // Validar CPF
        String cpf = dto.getCpf().replaceAll("[^0-9]", "");
        if (!CPFValidator.isValid(cpf)) {
            throw new BusinessException("CPF inválido");
        }

        if (clienteRepository.existsByCpf(cpf)) {
            throw new BusinessException("Cliente com CPF '" + cpf + "' já existe");
        }

        if (clienteRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Cliente com email '" + dto.getEmail() + "' já existe");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dto.getNome());
        cliente.setCpf(cpf);
        cliente.setEmail(dto.getEmail());
        cliente.setDataNascimento(dto.getDataNascimento());

        cliente = clienteRepository.save(cliente);
        return toResponseDTO(cliente);
    }

    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com id: " + id));

        // Validar CPF
        String cpf = dto.getCpf().replaceAll("[^0-9]", "");
        if (!CPFValidator.isValid(cpf)) {
            throw new BusinessException("CPF inválido");
        }

        // Verificar se CPF já existe em outro cliente
        if (!cliente.getCpf().equals(cpf) && clienteRepository.existsByCpf(cpf)) {
            throw new BusinessException("Cliente com CPF '" + cpf + "' já existe");
        }

        // Verificar se email já existe em outro cliente
        if (!cliente.getEmail().equals(dto.getEmail()) && clienteRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Cliente com email '" + dto.getEmail() + "' já existe");
        }

        cliente.setNome(dto.getNome());
        cliente.setCpf(cpf);
        cliente.setEmail(dto.getEmail());
        cliente.setDataNascimento(dto.getDataNascimento());

        cliente = clienteRepository.save(cliente);
        return toResponseDTO(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return clienteRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com id: " + id));
        return toResponseDTO(cliente);
    }

    @Transactional(readOnly = true)
    public Cliente buscarClienteEntity(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com id: " + id));

        // Cliente deve ter mais de 18 anos para realizar compras
        if (!cliente.isMaiorDeIdade()) {
            throw new BusinessException("Cliente deve ter mais de 18 anos para realizar compras");
        }

        return cliente;
    }

    private ClienteResponseDTO toResponseDTO(Cliente cliente) {
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setId(cliente.getId());
        dto.setNome(cliente.getNome());
        dto.setCpf(cliente.getCpf());
        dto.setEmail(cliente.getEmail());
        dto.setDataNascimento(cliente.getDataNascimento());
        dto.setDataCriacao(cliente.getDataCriacao());
        dto.setDataAtualizacao(cliente.getDataAtualizacao());
        return dto;
    }
}

