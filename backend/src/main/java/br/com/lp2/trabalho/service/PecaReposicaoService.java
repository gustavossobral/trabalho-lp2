package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.PecaReposicaoRequest;
import br.com.lp2.trabalho.dto.response.PecaReposicaoResponse;
import br.com.lp2.trabalho.exception.custom.EstoqueInsuficienteException;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegistroDuplicadoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.mapper.PecaReposicaoMapper;
import br.com.lp2.trabalho.model.PecaReposicao;
import br.com.lp2.trabalho.repository.PecaReposicaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PecaReposicaoService {

    private final PecaReposicaoRepository pecaRepository;
    private final PecaReposicaoMapper pecaMapper;

    @Transactional
    public PecaReposicaoResponse criar(PecaReposicaoRequest request) {
        if (pecaRepository.existsById(request.codigo())) {
            throw new RegistroDuplicadoException("Já existe uma peça com o código " + request.codigo() + ".");
        }
        return pecaMapper.toResponse(pecaRepository.save(pecaMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public List<PecaReposicaoResponse> listar() {
        return pecaRepository.findAll().stream().map(pecaMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PecaReposicaoResponse buscar(String codigo) {
        return pecaMapper.toResponse(buscarEntidade(codigo));
    }

    @Transactional
    public PecaReposicaoResponse atualizar(String codigo, PecaReposicaoRequest request) {
        PecaReposicao peca = buscarEntidade(codigo);
        // Estoque não muda aqui, só por reposição ou baixa
        pecaMapper.updateEntity(request, peca);
        return pecaMapper.toResponse(peca);
    }

    @Transactional
    public void remover(String codigo) {
        pecaRepository.delete(buscarEntidade(codigo));
        pecaRepository.flush();
    }

    @Transactional
    public PecaReposicaoResponse reporEstoque(String codigo, int quantidade) {
        PecaReposicao peca = buscarEntidade(codigo);
        reporEstoque(peca, quantidade);
        return pecaMapper.toResponse(peca);
    }

    @Transactional
    public PecaReposicaoResponse baixarEstoque(String codigo, int quantidade) {
        PecaReposicao peca = buscarEntidade(codigo);
        baixarEstoque(peca, quantidade);
        return pecaMapper.toResponse(peca);
    }

    public void reporEstoque(PecaReposicao peca, int quantidade) {
        validarQuantidade(quantidade);
        peca.setQuantidadeEstoque(peca.getQuantidadeEstoque() + quantidade);
    }

    public void baixarEstoque(PecaReposicao peca, int quantidade) {
        validarQuantidade(quantidade);
        if (peca.getQuantidadeEstoque() < quantidade) {
            throw new EstoqueInsuficienteException("Estoque insuficiente da peça " + peca.getCodigo()
                    + ": disponível " + peca.getQuantidadeEstoque() + ", solicitado " + quantidade + ".");
        }
        peca.setQuantidadeEstoque(peca.getQuantidadeEstoque() - quantidade);
    }

    public PecaReposicao buscarEntidade(String codigo) {
        return pecaRepository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada: " + codigo));
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
    }
}
