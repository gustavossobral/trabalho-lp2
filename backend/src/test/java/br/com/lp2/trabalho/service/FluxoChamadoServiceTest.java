package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.AdicionarPecaRequest;
import br.com.lp2.trabalho.dto.request.ChamadoIncidenteRequest;
import br.com.lp2.trabalho.dto.request.ChamadoRequisicaoRequest;
import br.com.lp2.trabalho.dto.request.ComputadorRequest;
import br.com.lp2.trabalho.dto.request.ImpressoraRequest;
import br.com.lp2.trabalho.dto.request.LoginRequest;
import br.com.lp2.trabalho.dto.request.PecaReposicaoRequest;
import br.com.lp2.trabalho.dto.request.SolicitanteRequest;
import br.com.lp2.trabalho.dto.request.TecnicoRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.dto.response.OrdemServicoResponse;
import br.com.lp2.trabalho.exception.custom.AcessoNegadoException;
import br.com.lp2.trabalho.exception.custom.CredenciaisInvalidasException;
import br.com.lp2.trabalho.exception.custom.CustoNaoAprovadoException;
import br.com.lp2.trabalho.exception.custom.EstoqueInsuficienteException;
import br.com.lp2.trabalho.exception.custom.LimiteChamadosAtivosException;
import br.com.lp2.trabalho.exception.custom.OrdemServicoFechadaException;
import br.com.lp2.trabalho.exception.custom.RegistroDuplicadoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.exception.custom.SessaoInvalidaException;
import br.com.lp2.trabalho.exception.custom.TransicaoStatusInvalidaException;
import br.com.lp2.trabalho.model.Computador;
import br.com.lp2.trabalho.model.Impressora;
import br.com.lp2.trabalho.model.enums.NivelUrgencia;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class FluxoChamadoServiceTest {

    private static final UsuarioAutenticado ANA = new UsuarioAutenticado("S1", "Ana", Perfil.SOLICITANTE);
    private static final UsuarioAutenticado CARLOS = new UsuarioAutenticado("S2", "Carlos", Perfil.SOLICITANTE);
    private static final UsuarioAutenticado BRUNO = new UsuarioAutenticado("T1", "Bruno", Perfil.TECNICO);
    private static final UsuarioAutenticado DIANA = new UsuarioAutenticado("T2", "Diana", Perfil.TECNICO);

    @Autowired private AutenticacaoService autenticacaoService;
    @Autowired private SolicitanteService solicitanteService;
    @Autowired private TecnicoService tecnicoService;
    @Autowired private EquipamentoService equipamentoService;
    @Autowired private PecaReposicaoService pecaService;
    @Autowired private ChamadoService chamadoService;
    @Autowired private OrdemServicoService ordemServicoService;

    @BeforeEach
    void setUp() {
        solicitanteService.criar(new SolicitanteRequest("S1", "Ana", "senha123", "Financeiro", "2001"));
        solicitanteService.criar(new SolicitanteRequest("S2", "Carlos", "senha123", "RH", "2002"));
        tecnicoService.criar(new TecnicoRequest("T1", "Bruno", "senha123", "Hardware"));
        tecnicoService.criar(new TecnicoRequest("T2", "Diana", "senha123", "Redes"));
        equipamentoService.criarComputador(new ComputadorRequest("PC-1", "Dell", "Financeiro", false, "i5", 16, "Linux"));
        equipamentoService.criarComputador(new ComputadorRequest("PC-G", "Dell", "RH", true, "i7", 32, "Windows"));
        equipamentoService.criarImpressora(new ImpressoraRequest("IMP-1", "HP", "RH", false, "Laser", true));
        pecaService.criar(new PecaReposicaoRequest("MEM8", "Memória 8GB", 150.0, 10));
    }

    private Integer abrirIncidente(String patrimonio, NivelUrgencia urgencia, boolean sistemaParado) {
        return chamadoService.abrirIncidente(new ChamadoIncidenteRequest(
                "PC não liga", urgencia, "S1", patrimonio, "Sem energia", sistemaParado), ANA).id();
    }

    private Integer abrirRequisicao() {
        return chamadoService.abrirRequisicao(new ChamadoRequisicaoRequest(
                "Upgrade", NivelUrgencia.BAIXA, "S1", "PC-1", "Lentidão"), ANA).id();
    }

    @Test
    void loginGeraSessaoComPerfilEFalhaComSenhaErrada() {
        var login = autenticacaoService.login(new LoginRequest("T1", "senha123"));
        assertThat(login.perfil()).isEqualTo(Perfil.TECNICO);
        assertThat(autenticacaoService.autenticar(login.token()).matricula()).isEqualTo("T1");

        autenticacaoService.logout(login.token());
        assertThatThrownBy(() -> autenticacaoService.autenticar(login.token())).isInstanceOf(SessaoInvalidaException.class);
        assertThatThrownBy(() -> autenticacaoService.login(new LoginRequest("S1", "errada")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void matriculaNaoPodeRepetirEntreTiposDeUsuario() {
        assertThatThrownBy(() -> tecnicoService.criar(new TecnicoRequest("S1", "X", "senha123", "Redes")))
                .isInstanceOf(RegistroDuplicadoException.class);
    }

    @Test
    void solicitanteSoAbreEConsultaOsProprioChamados() {
        assertThatThrownBy(() -> chamadoService.abrirIncidente(new ChamadoIncidenteRequest(
                "X", NivelUrgencia.BAIXA, "S1", "PC-1", "Y", false), CARLOS))
                .isInstanceOf(AcessoNegadoException.class);

        Integer id = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);
        assertThat(chamadoService.listar(null, CARLOS)).isEmpty();
        assertThat(chamadoService.listar(null, ANA)).hasSize(1);
        assertThatThrownBy(() -> chamadoService.buscar(id, CARLOS)).isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void prazoEDataLimiteVemDoTipoDeChamado() {
        ChamadoResponse incidente = chamadoService.buscar(abrirIncidente("PC-1", NivelUrgencia.ALTA, true), ANA);
        assertThat(incidente.tipo()).isEqualTo("INCIDENTE");
        assertThat(incidente.prazoHoras()).isEqualTo(2);

        ChamadoResponse requisicao = chamadoService.buscar(abrirRequisicao(), ANA);
        assertThat(requisicao.tipo()).isEqualTo("REQUISICAO");
        assertThat(requisicao.prazoHoras()).isEqualTo(120);
        assertThat(requisicao.dataLimite()).isEqualTo(requisicao.dataAbertura().plusHours(120));
    }

    @Test
    void fluxoCompletoCalculaCustoBaixaEstoqueELiberaTecnico() {
        Integer id = abrirIncidente("PC-1", NivelUrgencia.MEDIA, false);
        assertThat(chamadoService.assumir(id, BRUNO).status()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
        assertThat(tecnicoService.buscar("T1").chamadosAtivos()).isEqualTo(1);

        OrdemServicoResponse os = ordemServicoService.gerar(id, BRUNO);
        chamadoService.aguardarPeca(id, BRUNO);
        ordemServicoService.adicionarPeca(os.numeroOS(), new AdicionarPecaRequest("MEM8", 1), BRUNO);
        os = ordemServicoService.adicionarPeca(os.numeroOS(), new AdicionarPecaRequest("MEM8", 1), BRUNO);

        assertThat(chamadoService.buscar(id, BRUNO).status()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
        assertThat(os.pecasUtilizadas()).hasSize(1);
        assertThat(os.pecasUtilizadas().get(0).subtotal()).isEqualTo(300.0);
        assertThat(pecaService.buscar("MEM8").quantidadeEstoque()).isEqualTo(8);

        Integer numeroOS = os.numeroOS();
        assertThatThrownBy(() -> chamadoService.concluir(id, BRUNO)).isInstanceOf(RegraNegocioException.class);

        double total = ordemServicoService.fecharOrdemServico(numeroOS, "Troca de memória", BRUNO);
        assertThat(total).isEqualTo(300.0 + Computador.TAXA_MAO_DE_OBRA);
        assertThatThrownBy(() -> ordemServicoService.adicionarPeca(numeroOS, new AdicionarPecaRequest("MEM8", 1), BRUNO))
                .isInstanceOf(OrdemServicoFechadaException.class);

        assertThat(chamadoService.concluir(id, BRUNO).status()).isEqualTo(StatusChamado.CONCLUIDO);
        assertThat(tecnicoService.buscar("T1").chamadosAtivos()).isZero();
    }

    @Test
    void somenteTecnicoResponsavelAlteraOChamadoEAOrdem() {
        Integer id = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);
        chamadoService.assumir(id, BRUNO);
        Integer numeroOS = ordemServicoService.gerar(id, BRUNO).numeroOS();

        assertThatThrownBy(() -> chamadoService.concluir(id, DIANA)).isInstanceOf(AcessoNegadoException.class);
        assertThatThrownBy(() -> chamadoService.aguardarPeca(id, DIANA)).isInstanceOf(AcessoNegadoException.class);
        assertThatThrownBy(() -> ordemServicoService.adicionarPeca(numeroOS, new AdicionarPecaRequest("MEM8", 1), DIANA))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void equipamentoEmGarantiaNaoGeraCusto() {
        Integer id = abrirIncidente("PC-G", NivelUrgencia.BAIXA, false);
        chamadoService.assumir(id, BRUNO);
        Integer numeroOS = ordemServicoService.gerar(id, BRUNO).numeroOS();
        ordemServicoService.adicionarPeca(numeroOS, new AdicionarPecaRequest("MEM8", 2), BRUNO);

        assertThat(ordemServicoService.fecharOrdemServico(numeroOS, "Troca em garantia", BRUNO)).isZero();
    }

    @Test
    void impressoraEmRedeCobraAdicional() {
        Integer id = abrirIncidente("IMP-1", NivelUrgencia.BAIXA, false);
        chamadoService.assumir(id, BRUNO);
        Integer numeroOS = ordemServicoService.gerar(id, BRUNO).numeroOS();

        assertThat(ordemServicoService.fecharOrdemServico(numeroOS, "Reconfigurada", BRUNO))
                .isEqualTo(Impressora.TAXA_MAO_DE_OBRA + Impressora.ADICIONAL_REDE);
    }

    @Test
    void requisicaoSoRecebePecasAposAprovacaoDoProprioSolicitante() {
        Integer id = abrirRequisicao();
        chamadoService.assumir(id, BRUNO);
        Integer numeroOS = ordemServicoService.gerar(id, BRUNO).numeroOS();
        AdicionarPecaRequest peca = new AdicionarPecaRequest("MEM8", 1);

        assertThatThrownBy(() -> ordemServicoService.adicionarPeca(numeroOS, peca, BRUNO))
                .isInstanceOf(CustoNaoAprovadoException.class);
        assertThatThrownBy(() -> chamadoService.aprovarCusto(id, CARLOS)).isInstanceOf(AcessoNegadoException.class);

        chamadoService.aprovarCusto(id, ANA);
        assertThat(ordemServicoService.adicionarPeca(numeroOS, peca, BRUNO).pecasUtilizadas()).hasSize(1);
    }

    @Test
    void transicoesInvalidasSaoBloqueadas() {
        Integer id = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);

        assertThatThrownBy(() -> chamadoService.retomarAtendimento(id, BRUNO)).isInstanceOf(AcessoNegadoException.class);
        chamadoService.assumir(id, BRUNO);
        assertThatThrownBy(() -> chamadoService.assumir(id, DIANA)).isInstanceOf(TransicaoStatusInvalidaException.class);
        assertThatThrownBy(() -> chamadoService.retomarAtendimento(id, BRUNO))
                .isInstanceOf(TransicaoStatusInvalidaException.class);

        chamadoService.aguardarPeca(id, BRUNO);
        assertThat(chamadoService.retomarAtendimento(id, BRUNO).status()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
    }

    @Test
    void solicitanteSoCancelaAntesDoAtendimento() {
        Integer emAtendimento = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);
        chamadoService.assumir(emAtendimento, BRUNO);
        assertThatThrownBy(() -> chamadoService.cancelar(emAtendimento, ANA))
                .isInstanceOf(TransicaoStatusInvalidaException.class);

        Integer aberto = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);
        assertThatThrownBy(() -> chamadoService.cancelar(aberto, CARLOS)).isInstanceOf(AcessoNegadoException.class);
        assertThat(chamadoService.cancelar(aberto, ANA).status()).isEqualTo(StatusChamado.CANCELADO);
        assertThatThrownBy(() -> chamadoService.cancelar(aberto, ANA)).isInstanceOf(TransicaoStatusInvalidaException.class);

        assertThat(chamadoService.cancelar(emAtendimento, BRUNO).status()).isEqualTo(StatusChamado.CANCELADO);
        assertThat(tecnicoService.buscar("T1").chamadosAtivos()).isZero();
    }

    @Test
    void estoqueInsuficienteEQuantidadeInvalidaSaoRejeitados() {
        assertThatThrownBy(() -> pecaService.baixarEstoque("MEM8", 11)).isInstanceOf(EstoqueInsuficienteException.class);
        assertThatThrownBy(() -> pecaService.reporEstoque("MEM8", 0)).isInstanceOf(RegraNegocioException.class);
        assertThat(pecaService.reporEstoque("MEM8", 5).quantidadeEstoque()).isEqualTo(15);
    }

    @Test
    void tecnicoRespeitaLimiteDeChamadosAtivos() {
        for (int i = 0; i < TecnicoService.LIMITE_CHAMADOS_ATIVOS; i++) {
            chamadoService.assumir(abrirIncidente("PC-1", NivelUrgencia.BAIXA, false), BRUNO);
        }
        Integer excedente = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);

        assertThatThrownBy(() -> chamadoService.assumir(excedente, BRUNO)).isInstanceOf(LimiteChamadosAtivosException.class);
    }

    @Test
    void ordemServicoSoFechaComLaudoEUmaPorChamado() {
        Integer id = abrirIncidente("PC-1", NivelUrgencia.BAIXA, false);
        chamadoService.assumir(id, BRUNO);
        Integer numeroOS = ordemServicoService.gerar(id, BRUNO).numeroOS();

        assertThatThrownBy(() -> ordemServicoService.fecharOrdemServico(numeroOS, "  ", BRUNO))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> ordemServicoService.gerar(id, BRUNO)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void tecnicoNaoRemoveOProprioCadastro() {
        assertThatThrownBy(() -> tecnicoService.remover("T1", "T1")).isInstanceOf(RegraNegocioException.class);
    }
}
