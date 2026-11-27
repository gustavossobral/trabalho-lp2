package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.ChamadoIncidenteRequest;
import br.com.lp2.trabalho.dto.request.ChamadoRequisicaoRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.exception.custom.AcessoNegadoException;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.exception.custom.TransicaoStatusInvalidaException;
import br.com.lp2.trabalho.mapper.ChamadoMapper;
import br.com.lp2.trabalho.model.Chamado;
import br.com.lp2.trabalho.model.ChamadoIncidente;
import br.com.lp2.trabalho.model.ChamadoRequisicao;
import br.com.lp2.trabalho.model.Tecnico;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import br.com.lp2.trabalho.repository.ChamadoRepository;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChamadoService {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final Set<StatusChamado> STATUS_FINAIS = Set.of(StatusChamado.CONCLUIDO, StatusChamado.CANCELADO);

    private final ChamadoRepository chamadoRepository;
    private final ChamadoMapper chamadoMapper;
    private final SolicitanteService solicitanteService;
    private final TecnicoService tecnicoService;
    private final EquipamentoService equipamentoService;

    @Transactional
    public ChamadoResponse abrirIncidente(ChamadoIncidenteRequest request, UsuarioAutenticado usuario) {
        ChamadoIncidente chamado = chamadoMapper.toEntity(request);
        prepararAbertura(chamado, request.matriculaSolicitante(), request.patrimonioEquipamento(), usuario);
        return toResponse(chamadoRepository.save(chamado));
    }

    @Transactional
    public ChamadoResponse abrirRequisicao(ChamadoRequisicaoRequest request, UsuarioAutenticado usuario) {
        ChamadoRequisicao chamado = chamadoMapper.toEntity(request);
        chamado.setAprovacaoCusto(false);
        prepararAbertura(chamado, request.matriculaSolicitante(), request.patrimonioEquipamento(), usuario);
        return toResponse(chamadoRepository.save(chamado));
    }

    private void prepararAbertura(Chamado chamado, String matriculaSolicitante, String patrimonio, UsuarioAutenticado usuario) {
        if (usuario.isSolicitante() && !usuario.matricula().equals(matriculaSolicitante)) {
            throw new AcessoNegadoException("Solicitante só pode abrir chamados em seu próprio nome.");
        }
        chamado.setSolicitante(solicitanteService.buscarEntidade(matriculaSolicitante));
        chamado.setEquipamento(equipamentoService.buscarEntidade(patrimonio));
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now(FUSO));
    }

    // Solicitante só enxerga os próprios chamados; técnico enxerga todos
    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar(StatusChamado status, UsuarioAutenticado usuario) {
        List<Chamado> chamados;
        if (usuario.isSolicitante()) {
            chamados = status == null
                    ? chamadoRepository.findBySolicitanteMatricula(usuario.matricula())
                    : chamadoRepository.findBySolicitanteMatriculaAndStatus(usuario.matricula(), status);
        } else {
            chamados = status == null ? chamadoRepository.findAll() : chamadoRepository.findByStatus(status);
        }
        return chamados.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listarPorSolicitante(String matricula, UsuarioAutenticado usuario) {
        solicitanteService.validarAcessoAosDados(matricula, usuario);
        solicitanteService.buscarEntidade(matricula);
        return chamadoRepository.findBySolicitanteMatricula(matricula).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listarPorTecnico(String matricula) {
        tecnicoService.buscarEntidade(matricula);
        return chamadoRepository.findByTecnicoMatricula(matricula).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ChamadoResponse buscar(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        if (usuario.isSolicitante() && !isDono(chamado, usuario)) {
            throw new AcessoNegadoException("Solicitante só pode consultar os próprios chamados.");
        }
        return toResponse(chamado);
    }

    // O técnico logado assume o chamado para si
    @Transactional
    public ChamadoResponse assumir(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        validarStatus(chamado, "assumir", StatusChamado.ABERTO);

        Tecnico tecnico = tecnicoService.buscarEntidade(usuario.matricula());
        tecnicoService.incrementarAtivos(tecnico);

        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return toResponse(chamado);
    }

    @Transactional
    public ChamadoResponse aguardarPeca(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        exigirTecnicoResponsavel(chamado, usuario);
        validarStatus(chamado, "aguardar peça", StatusChamado.EM_ATENDIMENTO);
        chamado.setStatus(StatusChamado.AGUARDANDO_PECA);
        return toResponse(chamado);
    }

    @Transactional
    public ChamadoResponse retomarAtendimento(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        exigirTecnicoResponsavel(chamado, usuario);
        validarStatus(chamado, "retomar o atendimento", StatusChamado.AGUARDANDO_PECA);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return toResponse(chamado);
    }

    @Transactional
    public ChamadoResponse concluir(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        exigirTecnicoResponsavel(chamado, usuario);
        validarStatus(chamado, "concluir", StatusChamado.EM_ATENDIMENTO);

        if (chamado.getOrdemServico() != null && chamado.getOrdemServico().getDataEncerramento() == null) {
            throw new RegraNegocioException("Feche a ordem de serviço nº " + chamado.getOrdemServico().getNumeroOS()
                    + " antes de concluir o chamado.");
        }

        tecnicoService.decrementarAtivos(chamado.getTecnico());
        chamado.setStatus(StatusChamado.CONCLUIDO);
        return toResponse(chamado);
    }

    /*
     * Solicitante cancela só os próprios chamados e apenas antes do atendimento começar.
     * Técnico cancela chamados ainda sem técnico ou que ele mesmo atende.
     */
    @Transactional
    public ChamadoResponse cancelar(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        validarNaoFinalizado(chamado, "cancelar");

        if (usuario.isSolicitante()) {
            if (!isDono(chamado, usuario)) {
                throw new AcessoNegadoException("Solicitante só pode cancelar os próprios chamados.");
            }
            validarStatus(chamado, "cancelar (pelo solicitante)", StatusChamado.ABERTO);
        } else if (chamado.getTecnico() != null) {
            exigirTecnicoResponsavel(chamado, usuario);
        }

        if (chamado.getOrdemServico() != null) {
            throw new RegraNegocioException("Chamado já gerou a ordem de serviço nº "
                    + chamado.getOrdemServico().getNumeroOS() + " e não pode ser cancelado.");
        }

        if (chamado.getTecnico() != null) {
            tecnicoService.decrementarAtivos(chamado.getTecnico());
        }
        chamado.setStatus(StatusChamado.CANCELADO);
        return toResponse(chamado);
    }

    // Quem aprova o custo da requisição é o próprio solicitante que a abriu
    @Transactional
    public ChamadoResponse aprovarCusto(Integer id, UsuarioAutenticado usuario) {
        Chamado chamado = buscarEntidade(id);
        if (!(chamado instanceof ChamadoRequisicao requisicao)) {
            throw new RegraNegocioException("Apenas chamados de requisição possuem aprovação de custo.");
        }
        if (!isDono(chamado, usuario)) {
            throw new AcessoNegadoException("Apenas o solicitante da requisição pode aprovar o custo.");
        }
        validarNaoFinalizado(chamado, "aprovar o custo de");
        if (requisicao.isAprovacaoCusto()) {
            throw new RegraNegocioException("O custo desta requisição já foi aprovado.");
        }
        requisicao.setAprovacaoCusto(true);
        return toResponse(requisicao);
    }

    // Peça aplicada na OS: um chamado que aguardava peça volta para atendimento
    public void retomarAposPeca(Chamado chamado) {
        if (chamado.getStatus() == StatusChamado.AGUARDANDO_PECA) {
            chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        }
    }

    public void exigirTecnicoResponsavel(Chamado chamado, UsuarioAutenticado usuario) {
        if (chamado.getTecnico() == null || !chamado.getTecnico().getMatricula().equals(usuario.matricula())) {
            throw new AcessoNegadoException("Apenas o técnico responsável pelo chamado nº "
                    + chamado.getId() + " pode realizar esta operação.");
        }
    }

    public Chamado buscarEntidade(Integer id) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado: " + id));
        return Hibernate.unproxy(chamado, Chamado.class);
    }

    public void validarStatus(Chamado chamado, String acao, StatusChamado... permitidos) {
        for (StatusChamado status : permitidos) {
            if (chamado.getStatus() == status) {
                return;
            }
        }
        throw new TransicaoStatusInvalidaException("Não é possível " + acao + " o chamado nº " + chamado.getId()
                + " com status " + chamado.getStatus() + ".");
    }

    private void validarNaoFinalizado(Chamado chamado, String acao) {
        if (STATUS_FINAIS.contains(chamado.getStatus())) {
            throw new TransicaoStatusInvalidaException("Não é possível " + acao + " o chamado nº " + chamado.getId()
                    + " pois ele está " + chamado.getStatus() + ".");
        }
    }

    private boolean isDono(Chamado chamado, UsuarioAutenticado usuario) {
        return chamado.getSolicitante().getMatricula().equals(usuario.matricula());
    }

    private ChamadoResponse toResponse(Chamado chamado) {
        Chamado real = Hibernate.unproxy(chamado, Chamado.class);
        int prazo = real.calcularPrazoHoras();
        LocalDateTime dataLimite = real.calcularDataLimite();

        if (real instanceof ChamadoIncidente incidente) {
            return chamadoMapper.toResponse(incidente, prazo, dataLimite);
        }
        return chamadoMapper.toResponse((ChamadoRequisicao) real, prazo, dataLimite);
    }
}
