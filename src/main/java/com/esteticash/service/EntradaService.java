package com.esteticash.service;

import com.esteticash.model.*;
import com.esteticash.repository.RegistroEntradaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntradaService {

    private final RegistroEntradaRepository repo;

    public List<RegistroEntrada> listar(Long usuarioId, LocalDate ini, LocalDate fim) {
        if (ini != null && fim != null)
            return repo.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, ini, fim);
        return repo.findByUsuarioIdOrderByDataDesc(usuarioId);
    }

    public RegistroEntrada buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Entrada não encontrada"));
    }

    public RegistroEntrada salvar(RegistroEntrada e) { return repo.save(e); }

    public void deletar(Long id) { repo.deleteById(id); }
}
