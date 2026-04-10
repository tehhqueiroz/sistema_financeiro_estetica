package com.esteticash.service;

import com.esteticash.model.RegistroTransferencia;
import com.esteticash.repository.RegistroTransferenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final RegistroTransferenciaRepository repo;

    public List<RegistroTransferencia> listar(Long usuarioId, LocalDate ini, LocalDate fim) {
        if (ini != null && fim != null)
            return repo.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, ini, fim);
        return repo.findByUsuarioIdOrderByDataDesc(usuarioId);
    }

    public RegistroTransferencia buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Transferência não encontrada"));
    }

    public RegistroTransferencia salvar(RegistroTransferencia t) { return repo.save(t); }

    public void deletar(Long id) { repo.deleteById(id); }
}
