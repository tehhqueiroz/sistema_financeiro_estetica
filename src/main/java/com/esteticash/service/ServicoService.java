package com.esteticash.service;

import com.esteticash.model.Servico;
import com.esteticash.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository repo;

    public List<Servico> listar(Long usuarioId) {
        return repo.findByUsuarioIdOrderByNomeAsc(usuarioId);
    }

    public List<Servico> buscar(Long usuarioId, String nome) {
        if (nome == null || nome.isBlank()) return listar(usuarioId);
        return repo.findByUsuarioIdAndNomeContainingIgnoreCaseOrderByNomeAsc(usuarioId, nome);
    }

    public Servico buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Serviço não encontrado"));
    }

    public Servico salvar(Servico s) { return repo.save(s); }

    public void deletar(Long id) { repo.deleteById(id); }
}
