package com.esteticash.service;

import com.esteticash.model.RegistroSaida;
import com.esteticash.repository.RegistroSaidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaidaService {

    private final RegistroSaidaRepository repo;

    public List<RegistroSaida> listar(Long usuarioId, LocalDate ini, LocalDate fim) {
        if (ini != null && fim != null)
            return repo.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, ini, fim);
        return repo.findByUsuarioIdOrderByDataDesc(usuarioId);
    }

    public RegistroSaida buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Saída não encontrada"));
    }

    public RegistroSaida salvar(RegistroSaida s) { return repo.save(s); }

    public void deletar(Long id) { repo.deleteById(id); }
}
