package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.TecnicoAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.TecnicoRequest;
import br.com.lp2.trabalho.dto.response.TecnicoResponse;
import br.com.lp2.trabalho.exception.custom.LimiteChamadosAtivosException;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.mapper.TecnicoMapper;
import br.com.lp2.trabalho.model.Tecnico;
import br.com.lp2.trabalho.repository.ChamadoRepository;
import br.com.lp2.trabalho.repository.TecnicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TecnicoService {

    public static final int LIMITE_CHAMADOS_ATIVOS = 5;

    private final TecnicoRepository tecnicoRepository;
    private final ChamadoRepository chamadoRepository;
    private final TecnicoMapper tecnicoMapper;
    private final UsuarioService usuarioService;

    @Transactional
    public TecnicoResponse criar(TecnicoRequest request) {
        usuarioService.validarMatriculaDisponivel(request.matricula());
        Tecnico tecnico = tecnicoMapper.toEntity(request);
        tecnico.setChamadosAtivos(0);
        return tecnicoMapper.toResponse(tecnicoRepository.save(tecnico));
    }

    // Sem nenhum técnico ninguém conseguiria fazer os cadastros, então o primeiro é criado na inicialização
    @Transactional
    public void criarTecnicoInicialSeNecessario(TecnicoRequest request) {
        if (tecnicoRepository.count() == 0) {
            criar(request);
        }
    }

    @Transactional(readOnly = true)
    public List<TecnicoResponse> listar() {
        return tecnicoRepository.findAll().stream().map(tecnicoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TecnicoResponse buscar(String matricula) {
        return tecnicoMapper.toResponse(buscarEntidade(matricula));
    }

    @Transactional
    public TecnicoResponse atualizar(String matricula, TecnicoAtualizacaoRequest request) {
        Tecnico tecnico = buscarEntidade(matricula);
        tecnicoMapper.updateEntity(request, tecnico);
        usuarioService.alterarSenhaSeInformada(tecnico, request.senha());
        return tecnicoMapper.toResponse(tecnico);
    }

    @Transactional
    public void remover(String matricula, String matriculaLogado) {
        Tecnico tecnico = buscarEntidade(matricula);
        if (matricula.equals(matriculaLogado)) {
            throw new RegraNegocioException("Um técnico não pode remover o próprio cadastro.");
        }
        if (tecnico.getChamadosAtivos() > 0) {
            throw new RegraNegocioException("Técnico possui chamados ativos e não pode ser removido.");
        }
        if (!chamadoRepository.findByTecnicoMatricula(matricula).isEmpty()) {
            throw new RegraNegocioException("Técnico possui histórico de chamados e não pode ser removido.");
        }
        tecnicoRepository.delete(tecnico);
    }

    public Tecnico buscarEntidade(String matricula) {
        return tecnicoRepository.findById(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado: " + matricula));
    }

    public void incrementarAtivos(Tecnico tecnico) {
        if (tecnico.getChamadosAtivos() >= LIMITE_CHAMADOS_ATIVOS) {
            throw new LimiteChamadosAtivosException("Técnico " + tecnico.getMatricula()
                    + " já atende o limite de " + LIMITE_CHAMADOS_ATIVOS + " chamados ativos.");
        }
        tecnico.setChamadosAtivos(tecnico.getChamadosAtivos() + 1);
    }

    public void decrementarAtivos(Tecnico tecnico) {
        if (tecnico.getChamadosAtivos() <= 0) {
            throw new RegraNegocioException("Técnico " + tecnico.getMatricula() + " não possui chamados ativos.");
        }
        tecnico.setChamadosAtivos(tecnico.getChamadosAtivos() - 1);
    }
}
