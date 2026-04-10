package com.esteticash.repository;
import com.esteticash.model.RegistroEntrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RegistroEntradaRepository extends JpaRepository<RegistroEntrada, Long> {

    List<RegistroEntrada> findByUsuarioIdAndDataBetweenOrderByDataDesc(
        Long usuarioId, LocalDate inicio, LocalDate fim);

    List<RegistroEntrada> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    @Query("SELECT COALESCE(SUM(e.valorTotal),0) FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim")
    BigDecimal somarPorPeriodo(@Param("uid") Long uid,
                               @Param("ini") LocalDate ini,
                               @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(e.valorTotal),0) FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "AND e.notaFiscalEmitida = true")
    BigDecimal somarNfeEmitida(@Param("uid") Long uid,
                               @Param("ini") LocalDate ini,
                               @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(e.valorTotal),0) FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "AND e.notaFiscalEmitida = false")
    BigDecimal somarNfePendente(@Param("uid") Long uid,
                                @Param("ini") LocalDate ini,
                                @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(e.valorTotal),0) FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "AND e.cliente.tipoPessoa = 'PF'")
    BigDecimal somarPF(@Param("uid") Long uid,
                       @Param("ini") LocalDate ini,
                       @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(e.valorTotal),0) FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "AND e.cliente.tipoPessoa = 'PJ'")
    BigDecimal somarPJ(@Param("uid") Long uid,
                       @Param("ini") LocalDate ini,
                       @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(e.valorTotal * fp.percentualJuros / 100),0) " +
           "FROM RegistroEntrada e JOIN e.formaPagamento fp " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "AND fp.possuiJuros = true")
    BigDecimal somarTaxasCartao(@Param("uid") Long uid,
                                @Param("ini") LocalDate ini,
                                @Param("fim") LocalDate fim);

    // Dados para gráfico mensal
    @Query("SELECT FUNCTION('MONTH', e.data) as mes, FUNCTION('YEAR', e.data) as ano, " +
           "COALESCE(SUM(e.valorTotal),0) as total " +
           "FROM RegistroEntrada e " +
           "WHERE e.usuario.id = :uid AND e.data BETWEEN :ini AND :fim " +
           "GROUP BY FUNCTION('YEAR', e.data), FUNCTION('MONTH', e.data) " +
           "ORDER BY ano, mes")
    List<Object[]> graficoEntradas(@Param("uid") Long uid,
                                   @Param("ini") LocalDate ini,
                                   @Param("fim") LocalDate fim);
}
