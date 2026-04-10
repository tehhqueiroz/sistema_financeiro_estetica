package com.esteticash.service;

import com.esteticash.model.FormaPagamento;
import com.esteticash.repository.FormaPagamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FormaPagamentoService {

    private final FormaPagamentoRepository repo;

    public List<FormaPagamento> listar(Long usuarioId) {
        return repo.findByUsuarioIdOrderByNomeAsc(usuarioId);
    }

    public FormaPagamento buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Forma de pagamento não encontrada"));
    }

    public FormaPagamento salvar(FormaPagamento fp) { return repo.save(fp); }

    public void deletar(Long id) { repo.deleteById(id); }
}
