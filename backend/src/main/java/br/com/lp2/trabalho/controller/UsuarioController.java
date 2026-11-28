package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.LoginRequest;
import br.com.lp2.trabalho.dto.response.LoginResponse;
import br.com.lp2.trabalho.dto.response.UsuarioResponse;
import br.com.lp2.trabalho.seguranca.Publico;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import br.com.lp2.trabalho.service.AutenticacaoService;
import br.com.lp2.trabalho.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final AutenticacaoService autenticacaoService;
    private final UsuarioService usuarioService;

    @Publico
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(autenticacaoService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorization) {
        autenticacaoService.logout(authorization.replaceFirst("^Bearer ", ""));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me(UsuarioAutenticado usuario) {
        return ResponseEntity.ok(usuarioService.buscar(usuario.matricula()));
    }
}
