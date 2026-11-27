package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.SolicitanteAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.SolicitanteRequest;
import br.com.lp2.trabalho.dto.response.SolicitanteResponse;
import br.com.lp2.trabalho.exception.custom.AcessoNegadoException;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.mapper.SolicitanteMapper;
import br.com.lp2.trabalho.model.Solicitante;
import br.com.lp2.trabalho.repository.ChamadoRepository;
import br.com.lp2.trabalho.repository.SolicitanteRepository;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SolicitanteService {

    private final SolicitanteRepository solicitanteRepository;
    private final ChamadoRepository chamadoRepository;
    private final SolicitanteMapper solicitanteMapper;
    private final UsuarioService usuarioService;

    @Transactional
    public SolicitanteResponse criar(SolicitanteRequest request) {
        usuarioService.validarMatriculaDisponivel(request.matricula());
        return solicitanteMapper.toResponse(solicitanteRepository.save(solicitanteMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public List<SolicitanteResponse> listar() {
        return solicitanteRepository.findAll().stream().map(solicitanteMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SolicitanteResponse buscar(String matricula, UsuarioAutenticado usuario) {
        validarAcessoAosDados(matricula, usuario);
        return solicitanteMapper.toResponse(buscarEntidade(matricula));
    }

    @Transactional
    public SolicitanteResponse atualizar(String matricula, SolicitanteAtualizacaoRequest request, UsuarioAutenticado usuario) {
        validarAcessoAosDados(matricula, usuario);
        Solicitante solicitante = buscarEntidade(matricula);
        solicitanteMapper.updateEntity(request, solicitante);
        usuarioService.alterarSenhaSeInformada(solicitante, request.senha());
        return solicitanteMapper.toResponse(solicitante);
    }

    @Transactional
    public void remover(String matricula) {
        Solicitante solicitante = buscarEntidade(matricula);
        if (!chamadoRepository.findBySolicitanteMatricula(matricula).isEmpty()) {
            throw new RegraNegocioException("Solicitante possui chamados registrados e não pode ser removido.");
        }
        solicitanteRepository.delete(solicitante);
    }

    public Solicitante buscarEntidade(String matricula) {
        return solicitanteRepository.findById(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitante não encontrado: " + matricula));
    }

    // Solicitante só acessa os próprios dados; técnico acessa os de qualquer solicitante
    public void validarAcessoAosDados(String matricula, UsuarioAutenticado usuario) {
        if (usuario.isSolicitante() && !usuario.matricula().equals(matricula)) {
            throw new AcessoNegadoException("Solicitante só pode acessar os próprios dados.");
        }
    }
}
