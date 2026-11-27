package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.response.UsuarioResponse;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegistroDuplicadoException;
import br.com.lp2.trabalho.mapper.UsuarioMapper;
import br.com.lp2.trabalho.model.Usuario;
import br.com.lp2.trabalho.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(String matricula) {
        Usuario usuario = usuarioRepository.findById(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + matricula));
        return usuarioMapper.toResponse(usuario);
    }

    public boolean autenticar(Usuario usuario, String senha) {
        return usuario.getSenha() != null && usuario.getSenha().equals(senha);
    }

    // A matrícula identifica qualquer usuário, então não pode repetir entre solicitantes e técnicos
    public void validarMatriculaDisponivel(String matricula) {
        if (usuarioRepository.existsById(matricula)) {
            throw new RegistroDuplicadoException("Já existe um usuário com a matrícula " + matricula + ".");
        }
    }

    public void alterarSenhaSeInformada(Usuario usuario, String novaSenha) {
        if (novaSenha != null && !novaSenha.isBlank()) {
            usuario.setSenha(novaSenha);
        }
    }
}
