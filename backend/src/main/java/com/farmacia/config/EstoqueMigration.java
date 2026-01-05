package com.farmacia.config;

import com.farmacia.entity.Estoque;
import com.farmacia.entity.Medicamento;
import com.farmacia.repository.EstoqueRepository;
import com.farmacia.repository.MedicamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Migration para criar registros de estoque para medicamentos existentes no banco
 * que ainda não possuem registro na tabela estoque.
 * 
 * Esta migration deve executar ANTES do DataInitializer para garantir que
 * medicamentos já existentes tenham seus registros de estoque criados.
 */
@Configuration
@Profile("!test")
public class EstoqueMigration {

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @Bean
    @Order(1) // Executar antes do DataInitializer
    @Transactional
    public CommandLineRunner migrarEstoqueExistente() {
        return args -> {
            // Buscar todos os medicamentos
            List<Medicamento> medicamentos = medicamentoRepository.findAll();

            int criados = 0;
            for (Medicamento medicamento : medicamentos) {
                // Verificar se já existe registro de estoque
                if (!estoqueRepository.existsByMedicamentoId(medicamento.getId())) {
                    // Criar registro de estoque inicial
                    Estoque estoque = new Estoque();
                    estoque.setMedicamento(medicamento);
                    // Usar quantidade do medicamento se existir, senão 0
                    estoque.setQuantidadeAtual(medicamento.getQuantidadeEstoque() != null ? medicamento.getQuantidadeEstoque() : 0);
                    estoqueRepository.save(estoque);
                    criados++;
                }
            }

            if (criados > 0) {
                System.out.println("=== MIGRAÇÃO DE ESTOQUE ===");
                System.out.println("✓ " + criados + " registros de estoque criados para medicamentos existentes");
            }
        };
    }
}

