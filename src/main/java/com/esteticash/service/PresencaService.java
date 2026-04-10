package com.esteticash.service;

import com.esteticash.dto.SessaoPendenteDTO;
import com.esteticash.model.*;
import com.esteticash.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PresencaService {

    private final RegistroPresencaRepository presencaRepo;
    private final RegistroEntradaRepository entradaRepo;

    public List<RegistroPresenca> listar(Long usuarioId, String nomeCliente) {
        return presencaRepo.filtrarPorCliente(usuarioId, nomeCliente);
    }

    public RegistroPresenca salvar(RegistroPresenca p) { return presencaRepo.save(p); }

    public void deletar(Long id) { presencaRepo.deleteById(id); }

    public List<SessaoPendenteDTO> sessoesPendentes(Long usuarioId, String nomeCliente) {
        List<RegistroEntrada> entradas = entradaRepo.findByUsuarioIdOrderByDataDesc(usuarioId);
        return entradas.stream()
            .filter(e -> nomeCliente == null || nomeCliente.isBlank()
                    || (e.getCliente() != null && e.getCliente().getNome()
                            .toLowerCase().contains(nomeCliente.toLowerCase())))
            .map(e -> {
                int utilizadas = presencaRepo.countByEntradaId(e.getId());
                int pendentes = e.getQtdSessoes() - utilizadas;
                if (pendentes <= 0) return null;
                return new SessaoPendenteDTO(
                    e.getId(),
                    e.getData(),
                    e.getServico() != null ? e.getServico().getNome() : "",
                    e.getCliente() != null ? e.getCliente().getNome() : "",
                    e.getQtdSessoes(),
                    utilizadas,
                    pendentes
                );
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
}
