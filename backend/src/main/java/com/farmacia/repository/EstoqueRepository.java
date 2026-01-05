package com.farmacia.repository;

import com.farmacia.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    Optional<Estoque> findByMedicamentoId(Long medicamentoId);
    boolean existsByMedicamentoId(Long medicamentoId);
    
    @Query("SELECT e FROM Estoque e JOIN e.medicamento m WHERE m.ativo = true AND m.deleted = false AND e.quantidadeAtual < :limite")
    List<Estoque> findEstoqueBaixo(@Param("limite") Integer limite);
}

