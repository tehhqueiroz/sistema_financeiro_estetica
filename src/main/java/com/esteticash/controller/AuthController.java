package com.esteticash.controller;

import com.esteticash.dto.LoginRequest;
import com.esteticash.model.Usuario;
import com.esteticash.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authManager;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpSession session) {
        try {
            var token = new UsernamePasswordAuthenticationToken(req.email, req.senha);
            Authentication auth = authManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
            session.setAttribute("SPRING_SECURITY_CONTEXT",
                    SecurityContextHolder.getContext());

            Usuario u = usuarioService.buscarPorEmail(req.email);
            return ResponseEntity.ok(Map.of(
                    "id", u.getId(),
                    "nome", u.getNome(),
                    "email", u.getEmail()
            ));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("erro", "E-mail ou senha inválidos"));
        }
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Map<String, String> body) {
        try {
            Usuario u = usuarioService.cadastrar(
                    body.get("nome"), body.get("email"), body.get("senha"));
            return ResponseEntity.ok(Map.of(
                    "id", u.getId(),
                    "nome", u.getNome(),
                    "email", u.getEmail()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("erro", "Não autenticado"));
        }
        Usuario u = usuarioService.buscarPorEmail(auth.getName());
        return ResponseEntity.ok(Map.of(
                "id", u.getId(), "nome", u.getNome(), "email", u.getEmail()));
    }
}
