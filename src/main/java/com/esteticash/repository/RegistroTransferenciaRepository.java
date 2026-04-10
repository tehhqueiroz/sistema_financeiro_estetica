package com.esteticash.repository;
import com.esteticash.model.RegistroTransferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RegistroTransferenciaRepository extends JpaRepository<RegistroTransferencia, Long> {
    List<RegistroTransferencia> findByUsuarioIdAndDataBetweenOrderByDataDesc(
        Long usuarioId, LocalDate inicio, LocalDate fim);

    List<RegistroTransferencia> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    @Query("SELECT COALESCE(SUM(t.valor),0) FROM RegistroTransferencia t " +
           "WHERE t.usuario.id = :uid AND t.data BETWEEN :ini AND :fim")
    BigDecimal somarPorPeriodo(@Param("uid") Long uid,
                               @Param("ini") LocalDate ini,
                               @Param("fim") LocalDate fim);
}
