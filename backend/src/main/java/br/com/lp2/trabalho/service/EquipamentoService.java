package br.com.lp2.trabalho.service;

import br.com.lp2.trabalho.dto.request.ComputadorRequest;
import br.com.lp2.trabalho.dto.request.ImpressoraRequest;
import br.com.lp2.trabalho.dto.response.EquipamentoResponse;
import br.com.lp2.trabalho.exception.custom.RecursoNaoEncontradoException;
import br.com.lp2.trabalho.exception.custom.RegistroDuplicadoException;
import br.com.lp2.trabalho.exception.custom.RegraNegocioException;
import br.com.lp2.trabalho.mapper.EquipamentoMapper;
import br.com.lp2.trabalho.model.Computador;
import br.com.lp2.trabalho.model.Equipamento;
import br.com.lp2.trabalho.model.Impressora;
import br.com.lp2.trabalho.repository.EquipamentoRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final EquipamentoMapper equipamentoMapper;

    @Transactional
    public EquipamentoResponse criarComputador(ComputadorRequest request) {
        validarPatrimonioDisponivel(request.patrimonio());
        return toResponse(equipamentoRepository.save(equipamentoMapper.toEntity(request)));
    }

    @Transactional
    public EquipamentoResponse criarImpressora(ImpressoraRequest request) {
        validarPatrimonioDisponivel(request.patrimonio());
        return toResponse(equipamentoRepository.save(equipamentoMapper.toEntity(request)));
    }

    @Transactional
    public EquipamentoResponse atualizarComputador(String patrimonio, ComputadorRequest request) {
        if (!(buscarEntidade(patrimonio) instanceof Computador computador)) {
            throw new RegraNegocioException("O equipamento " + patrimonio + " não é um computador.");
        }
        equipamentoMapper.updateEntity(request, computador);
        return toResponse(computador);
    }

    @Transactional
    public EquipamentoResponse atualizarImpressora(String patrimonio, ImpressoraRequest request) {
        if (!(buscarEntidade(patrimonio) instanceof Impressora impressora)) {
            throw new RegraNegocioException("O equipamento " + patrimonio + " não é uma impressora.");
        }
        equipamentoMapper.updateEntity(request, impressora);
        return toResponse(impressora);
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listar() {
        return equipamentoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoResponse buscar(String patrimonio) {
        return toResponse(buscarEntidade(patrimonio));
    }

    @Transactional
    public void remover(String patrimonio) {
        equipamentoRepository.delete(buscarEntidade(patrimonio));
        equipamentoRepository.flush();
    }

    public Equipamento buscarEntidade(String patrimonio) {
        Equipamento equipamento = equipamentoRepository.findById(patrimonio)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento não encontrado: " + patrimonio));
        return Hibernate.unproxy(equipamento, Equipamento.class);
    }

    private void validarPatrimonioDisponivel(String patrimonio) {
        if (equipamentoRepository.existsById(patrimonio)) {
            throw new RegistroDuplicadoException("Já existe um equipamento com o patrimônio " + patrimonio + ".");
        }
    }

    private EquipamentoResponse toResponse(Equipamento equipamento) {
        Equipamento real = Hibernate.unproxy(equipamento, Equipamento.class);
        if (real instanceof Computador computador) {
            return equipamentoMapper.toResponse(computador);
        }
        return equipamentoMapper.toResponse((Impressora) real);
    }
}
