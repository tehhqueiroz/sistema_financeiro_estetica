package com.esteticash.repository;
import com.esteticash.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByUsuarioIdOrderByNomeAsc(Long usuarioId);
    List<Cliente> findByUsuarioIdAndNomeContainingIgnoreCaseOrderByNomeAsc(Long usuarioId, String nome);
}
