package com.esteticash.repository;
import com.esteticash.model.RegistroSaida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RegistroSaidaRepository extends JpaRepository<RegistroSaida, Long> {
    List<RegistroSaida> findByUsuarioIdAndDataBetweenOrderByDataDesc(
        Long usuarioId, LocalDate inicio, LocalDate fim);

    List<RegistroSaida> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    @Query("SELECT COALESCE(SUM(s.valor),0) FROM RegistroSaida s " +
           "WHERE s.usuario.id = :uid AND s.data BETWEEN :ini AND :fim")
    BigDecimal somarPorPeriodo(@Param("uid") Long uid,
                               @Param("ini") LocalDate ini,
                               @Param("fim") LocalDate fim);

    @Query("SELECT FUNCTION('MONTH', s.data) as mes, FUNCTION('YEAR', s.data) as ano, " +
           "COALESCE(SUM(s.valor),0) as total " +
           "FROM RegistroSaida s " +
           "WHERE s.usuario.id = :uid AND s.data BETWEEN :ini AND :fim " +
           "GROUP BY FUNCTION('YEAR', s.data), FUNCTION('MONTH', s.data) " +
           "ORDER BY ano, mes")
    List<Object[]> graficoSaidas(@Param("uid") Long uid,
                                 @Param("ini") LocalDate ini,
                                 @Param("fim") LocalDate fim);
}
