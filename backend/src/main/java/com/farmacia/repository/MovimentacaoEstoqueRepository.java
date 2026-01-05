package com.farmacia.repository;

import com.farmacia.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {
    List<MovimentacaoEstoque> findByMedicamentoIdOrderByDataMovimentacaoDesc(Long medicamentoId);
}

