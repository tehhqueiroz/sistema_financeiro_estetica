package com.esteticash.service;

import com.esteticash.model.Cliente;
import com.esteticash.model.Usuario;
import com.esteticash.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;

    public List<Cliente> listar(Long usuarioId) {
        return repo.findByUsuarioIdOrderByNomeAsc(usuarioId);
    }

    public List<Cliente> buscar(Long usuarioId, String nome) {
        if (nome == null || nome.isBlank()) return listar(usuarioId);
        return repo.findByUsuarioIdAndNomeContainingIgnoreCaseOrderByNomeAsc(usuarioId, nome);
    }

    public Cliente buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
    }

    public Cliente salvar(Cliente cliente) {
        return repo.save(cliente);
    }

    public void deletar(Long id) {
        repo.deleteById(id);
    }
}
