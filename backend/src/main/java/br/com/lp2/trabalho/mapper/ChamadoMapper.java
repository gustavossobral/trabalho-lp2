package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.request.ChamadoIncidenteRequest;
import br.com.lp2.trabalho.dto.request.ChamadoRequisicaoRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.model.ChamadoIncidente;
import br.com.lp2.trabalho.model.ChamadoRequisicao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;

@Mapper
public interface ChamadoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataAbertura", ignore = true)
    @Mapping(target = "solicitante", ignore = true)
    @Mapping(target = "tecnico", ignore = true)
    @Mapping(target = "equipamento", ignore = true)
    @Mapping(target = "ordemServico", ignore = true)
    ChamadoIncidente toEntity(ChamadoIncidenteRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataAbertura", ignore = true)
    @Mapping(target = "solicitante", ignore = true)
    @Mapping(target = "tecnico", ignore = true)
    @Mapping(target = "equipamento", ignore = true)
    @Mapping(target = "ordemServico", ignore = true)
    @Mapping(target = "aprovacaoCusto", ignore = true)
    ChamadoRequisicao toEntity(ChamadoRequisicaoRequest request);

    @Mapping(target = "matriculaSolicitante", source = "chamado.solicitante.matricula")
    @Mapping(target = "nomeSolicitante", source = "chamado.solicitante.nome")
    @Mapping(target = "matriculaTecnico", source = "chamado.tecnico.matricula")
    @Mapping(target = "nomeTecnico", source = "chamado.tecnico.nome")
    @Mapping(target = "patrimonioEquipamento", source = "chamado.equipamento.patrimonio")
    @Mapping(target = "numeroOrdemServico", source = "chamado.ordemServico.numeroOS")
    @Mapping(target = "justificativa", ignore = true)
    @Mapping(target = "aprovacaoCusto", ignore = true)
    ChamadoResponse toResponse(ChamadoIncidente chamado, Integer prazoHoras, LocalDateTime dataLimite);

    @Mapping(target = "matriculaSolicitante", source = "chamado.solicitante.matricula")
    @Mapping(target = "nomeSolicitante", source = "chamado.solicitante.nome")
    @Mapping(target = "matriculaTecnico", source = "chamado.tecnico.matricula")
    @Mapping(target = "nomeTecnico", source = "chamado.tecnico.nome")
    @Mapping(target = "patrimonioEquipamento", source = "chamado.equipamento.patrimonio")
    @Mapping(target = "numeroOrdemServico", source = "chamado.ordemServico.numeroOS")
    @Mapping(target = "sintomaCritico", ignore = true)
    @Mapping(target = "sistemaParado", ignore = true)
    ChamadoResponse toResponse(ChamadoRequisicao chamado, Integer prazoHoras, LocalDateTime dataLimite);
}
