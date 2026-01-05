package com.farmacia.repository;

import com.farmacia.entity.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
    Optional<Medicamento> findByNome(String nome);
    boolean existsByNome(String nome);
    List<Medicamento> findByAtivoTrueAndDeletedFalse();
    List<Medicamento> findByAtivoTrueAndDeletedFalseAndQuantidadeEstoqueLessThan(Integer limite);
    
    @Query("SELECT m FROM Medicamento m WHERE m.ativo = true AND m.deleted = false AND m.dataValidade BETWEEN :hoje AND :dataLimite")
    List<Medicamento> findMedicamentosComValidadeProxima(@Param("hoje") LocalDate hoje, @Param("dataLimite") LocalDate dataLimite);
    
    @Query("SELECT COUNT(v) > 0 FROM Venda v JOIN v.itens i WHERE i.medicamento.id = :medicamentoId")
    boolean hasVendas(@Param("medicamentoId") Long medicamentoId);
}

