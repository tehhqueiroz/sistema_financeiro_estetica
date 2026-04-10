package com.esteticash.repository;
import com.esteticash.model.RegistroPresenca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RegistroPresencaRepository extends JpaRepository<RegistroPresenca, Long> {
    List<RegistroPresenca> findByUsuarioIdOrderByDataDesc(Long usuarioId);
    int countByEntradaId(Long entradaId);

    @Query("SELECT p FROM RegistroPresenca p " +
           "WHERE p.usuario.id = :uid " +
           "AND (:nomeCliente IS NULL OR LOWER(p.cliente.nome) LIKE LOWER(CONCAT('%',:nomeCliente,'%'))) " +
           "ORDER BY p.data DESC")
    List<RegistroPresenca> filtrarPorCliente(@Param("uid") Long uid,
                                             @Param("nomeCliente") String nomeCliente);
}
