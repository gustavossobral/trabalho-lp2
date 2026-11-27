package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.AdicionarPecaRequest;
import br.com.lp2.trabalho.dto.response.ItemPecaResponse;
import br.com.lp2.trabalho.dto.response.OrdemServicoResponse;
import br.com.lp2.trabalho.exception.custom.AcessoNegadoException;
import br.com.lp2.trabalho.exception.custom.CustoNaoAprovadoException;
import br.com.lp2.trabalho.exception.custom.OrdemServicoFechadaException;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.mapper.OrdemServicoMapper;
import br.com.lp2.trabalho.model.Chamado;
import br.com.lp2.trabalho.model.ItemPeca;
import br.com.lp2.trabalho.model.OrdemServico;
import br.com.lp2.trabalho.model.PecaReposicao;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import br.com.lp2.trabalho.repository.OrdemServicoRepository;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private final OrdemServicoRepository ordemServicoRepository;
    private final OrdemServicoMapper ordemServicoMapper;
    private final ChamadoService chamadoService;
    private final PecaReposicaoService pecaService;

    @Transactional
    public OrdemServicoResponse gerar(Integer chamadoId, UsuarioAutenticado usuario) {
        Chamado chamado = chamadoService.buscarEntidade(chamadoId);
        chamadoService.exigirTecnicoResponsavel(chamado, usuario);
        chamadoService.validarStatus(chamado, "gerar ordem de serviço para", StatusChamado.EM_ATENDIMENTO);

        if (ordemServicoRepository.existsByChamadoId(chamadoId)) {
            throw new RegraNegocioException("O chamado nº " + chamadoId + " já possui ordem de serviço.");
        }

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setChamado(chamado);
        ordemServico.setTecnico(chamado.getTecnico());
        ordemServico.setValorTotal(0.0);
        chamado.setOrdemServico(ordemServico);

        return toResponse(ordemServicoRepository.save(ordemServico));
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> listar() {
        return ordemServicoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscar(Integer numeroOS) {
        return toResponse(buscarEntidade(numeroOS));
    }

    @Transactional
    public OrdemServicoResponse adicionarPeca(Integer numeroOS, AdicionarPecaRequest request, UsuarioAutenticado usuario) {
        OrdemServico ordemServico = buscarEntidade(numeroOS);
        exigirTecnicoDaOrdem(ordemServico, usuario);
        validarAberta(ordemServico);

        Chamado chamado = chamadoService.buscarEntidade(ordemServico.getChamado().getId());
        chamadoService.validarStatus(chamado, "adicionar peças ao",
                StatusChamado.EM_ATENDIMENTO, StatusChamado.AGUARDANDO_PECA);

        if (!chamado.podeReceberPecas()) {
            throw new CustoNaoAprovadoException("A requisição nº " + chamado.getId()
                    + " precisa ter o custo aprovado pelo solicitante antes de receber peças.");
        }

        PecaReposicao peca = pecaService.buscarEntidade(request.codigoPeca());
        int quantidade = request.quantidade();
        pecaService.baixarEstoque(peca, quantidade);

        // Peça repetida soma a quantidade no item existente
        ItemPeca item = ordemServico.getPecasUtilizadas().stream()
                .filter(i -> i.getPeca().getCodigo().equals(peca.getCodigo()))
                .findFirst()
                .orElseGet(() -> novoItem(ordemServico, peca));
        item.setQuantidade(item.getQuantidade() + quantidade);

        chamadoService.retomarAposPeca(chamado);
        return toResponse(ordemServico);
    }

    @Transactional
    public double fecharOrdemServico(Integer numeroOS, String laudoTecnico, UsuarioAutenticado usuario) {
        OrdemServico ordemServico = buscarEntidade(numeroOS);
        exigirTecnicoDaOrdem(ordemServico, usuario);
        validarAberta(ordemServico);

        Chamado chamado = chamadoService.buscarEntidade(ordemServico.getChamado().getId());
        chamadoService.validarStatus(chamado, "fechar a ordem de serviço do", StatusChamado.EM_ATENDIMENTO);

        if (laudoTecnico == null || laudoTecnico.isBlank()) {
            throw new RegraNegocioException("O laudo técnico é obrigatório para fechar a ordem de serviço.");
        }

        double valorTotal = chamado.getEquipamento().calcularCustoManutencao(ordemServico.getPecasUtilizadas());

        ordemServico.setLaudoTecnico(laudoTecnico.trim());
        ordemServico.setValorTotal(valorTotal);
        ordemServico.setDataEncerramento(LocalDateTime.now(FUSO));
        return valorTotal;
    }

    @Transactional
    public OrdemServicoResponse fechar(Integer numeroOS, String laudoTecnico, UsuarioAutenticado usuario) {
        fecharOrdemServico(numeroOS, laudoTecnico, usuario);
        return toResponse(buscarEntidade(numeroOS));
    }

    public boolean isAberta(OrdemServico ordemServico) {
        return ordemServico.getDataEncerramento() == null;
    }

    public OrdemServico buscarEntidade(Integer numeroOS) {
        return ordemServicoRepository.findById(numeroOS)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de serviço não encontrada: " + numeroOS));
    }

    private void exigirTecnicoDaOrdem(OrdemServico ordemServico, UsuarioAutenticado usuario) {
        if (!ordemServico.getTecnico().getMatricula().equals(usuario.matricula())) {
            throw new AcessoNegadoException("Apenas o técnico que executa a ordem de serviço nº "
                    + ordemServico.getNumeroOS() + " pode alterá-la.");
        }
    }

    private void validarAberta(OrdemServico ordemServico) {
        if (!isAberta(ordemServico)) {
            throw new OrdemServicoFechadaException("A ordem de serviço nº " + ordemServico.getNumeroOS() + " já está fechada.");
        }
    }

    private ItemPeca novoItem(OrdemServico ordemServico, PecaReposicao peca) {
        ItemPeca item = new ItemPeca();
        item.setOrdemServico(ordemServico);
        item.setPeca(peca);
        item.setPrecoUnitario(peca.getPrecoUnitario());
        item.setQuantidade(0);
        ordemServico.getPecasUtilizadas().add(item);
        return item;
    }

    private OrdemServicoResponse toResponse(OrdemServico ordemServico) {
        List<ItemPecaResponse> itens = ordemServico.getPecasUtilizadas().stream()
                .map(item -> ordemServicoMapper.toResponse(item, item.calcularSubtotal()))
                .toList();
        return ordemServicoMapper.toResponse(ordemServico, itens, isAberta(ordemServico));
    }
}
