package com.esteticash.controller;

import com.esteticash.model.Cliente;
import com.esteticash.model.Usuario;
import com.esteticash.service.ClienteService;
import com.esteticash.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;
    private final UsuarioService usuarioService;

    private Usuario usuario(Authentication auth) {
        return usuarioService.buscarPorEmail(auth.getName());
    }

    @GetMapping
    public List<Cliente> listar(@RequestParam(required = false) String q, Authentication auth) {
        return service.buscar(usuario(auth).getId(), q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Cliente> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        Usuario u = usuario(auth);
        Cliente c = Cliente.builder()
                .usuario(u)
                .nome((String) body.get("nome"))
                .ddi((String) body.getOrDefault("ddi", "+55"))
                .celular((String) body.get("celular"))
                .tipoPessoa(body.get("tipoPessoa") != null
                        ? Cliente.TipoPessoa.valueOf((String) body.get("tipoPessoa")) : null)
                .cpf((String) body.get("cpf"))
                .email((String) body.get("email"))
                .cep((String) body.get("cep"))
                .rua((String) body.get("rua"))
                .numero((String) body.get("numero"))
                .complemento((String) body.get("complemento"))
                .bairro((String) body.get("bairro"))
                .cidade((String) body.get("cidade"))
                .estado((String) body.get("estado"))
                .redeSocial((String) body.get("redeSocial"))
                .observacoesSaude((String) body.get("observacoesSaude"))
                .build();
        return ResponseEntity.ok(service.salvar(c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> editar(@PathVariable Long id,
                                          @RequestBody Map<String, Object> body) {
        Cliente c = service.buscarPorId(id);
        if (body.containsKey("nome"))     c.setNome((String) body.get("nome"));
        if (body.containsKey("celular"))  c.setCelular((String) body.get("celular"));
        if (body.containsKey("ddi"))      c.setDdi((String) body.get("ddi"));
        if (body.containsKey("tipoPessoa") && body.get("tipoPessoa") != null)
            c.setTipoPessoa(Cliente.TipoPessoa.valueOf((String) body.get("tipoPessoa")));
        if (body.containsKey("cpf"))      c.setCpf((String) body.get("cpf"));
        if (body.containsKey("email"))    c.setEmail((String) body.get("email"));
        if (body.containsKey("cep"))      c.setCep((String) body.get("cep"));
        if (body.containsKey("rua"))      c.setRua((String) body.get("rua"));
        if (body.containsKey("numero"))   c.setNumero((String) body.get("numero"));
        if (body.containsKey("complemento")) c.setComplemento((String) body.get("complemento"));
        if (body.containsKey("bairro"))   c.setBairro((String) body.get("bairro"));
        if (body.containsKey("cidade"))   c.setCidade((String) body.get("cidade"));
        if (body.containsKey("estado"))   c.setEstado((String) body.get("estado"));
        if (body.containsKey("redeSocial")) c.setRedeSocial((String) body.get("redeSocial"));
        if (body.containsKey("observacoesSaude")) c.setObservacoesSaude((String) body.get("observacoesSaude"));
        return ResponseEntity.ok(service.salvar(c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
