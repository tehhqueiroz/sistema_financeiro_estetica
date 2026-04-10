package com.esteticash.service;

import com.esteticash.model.Usuario;
import com.esteticash.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public Usuario cadastrar(String nome, String email, String senha) {
        if (repo.existsByEmail(email))
            throw new IllegalArgumentException("E-mail já cadastrado");
        return repo.save(Usuario.builder()
                .nome(nome)
                .email(email)
                .senhaHash(encoder.encode(senha))
                .build());
    }

    public Usuario buscarPorEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    public Usuario buscarPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = buscarPorEmail(email);
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getSenhaHash())
                .roles("USER")
                .build();
    }
}
