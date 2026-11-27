package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.LoginRequest;
import br.com.lp2.trabalho.dto.response.LoginResponse;
import br.com.lp2.trabalho.exception.custom.AcessoNegadoException;
import br.com.lp2.trabalho.exception.custom.CredenciaisInvalidasException;
import br.com.lp2.trabalho.exception.custom.SessaoInvalidaException;
import br.com.lp2.trabalho.model.Usuario;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.repository.UsuarioRepository;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    public static final Duration DURACAO_SESSAO = Duration.ofHours(8);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();

    private record Sessao(String matricula, Instant expiraEm) {
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findById(request.matricula())
                .filter(u -> usuarioService.autenticar(u, request.senha()))
                .orElseThrow(() -> new CredenciaisInvalidasException("Matrícula ou senha inválidas."));

        String token = UUID.randomUUID().toString();
        sessoes.put(token, new Sessao(usuario.getMatricula(), Instant.now().plus(DURACAO_SESSAO)));
        return new LoginResponse(token, usuario.getMatricula(), usuario.getNome(), usuario.getPerfil());
    }

    public void logout(String token) {
        if (token != null) {
            sessoes.remove(token);
        }
    }

    @Transactional(readOnly = true)
    public UsuarioAutenticado autenticar(String token) {
        if (token == null || token.isBlank()) {
            throw new SessaoInvalidaException("Faça login para continuar.");
        }

        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            throw new SessaoInvalidaException("Sessão inválida. Faça login novamente.");
        }
        if (Instant.now().isAfter(sessao.expiraEm())) {
            sessoes.remove(token);
            throw new SessaoInvalidaException("Sessão expirada. Faça login novamente.");
        }

        Usuario usuario = usuarioRepository.findById(sessao.matricula()).orElse(null);
        if (usuario == null) {
            sessoes.remove(token);
            throw new SessaoInvalidaException("Usuário da sessão não existe mais.");
        }
        return new UsuarioAutenticado(usuario.getMatricula(), usuario.getNome(), usuario.getPerfil());
    }

    public void verificarPerfil(UsuarioAutenticado usuario, Perfil... permitidos) {
        if (!Arrays.asList(permitidos).contains(usuario.perfil())) {
            throw new AcessoNegadoException("O perfil " + usuario.perfil() + " não tem permissão para esta operação.");
        }
    }
}
