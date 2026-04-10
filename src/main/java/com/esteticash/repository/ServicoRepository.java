package com.esteticash.repository;
import com.esteticash.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findByUsuarioIdOrderByNomeAsc(Long usuarioId);
    List<Servico> findByUsuarioIdAndNomeContainingIgnoreCaseOrderByNomeAsc(Long usuarioId, String nome);
}
