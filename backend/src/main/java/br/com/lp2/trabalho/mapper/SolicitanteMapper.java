package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.request.SolicitanteAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.SolicitanteRequest;
import br.com.lp2.trabalho.dto.response.SolicitanteResponse;
import br.com.lp2.trabalho.model.Solicitante;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface SolicitanteMapper {

    Solicitante toEntity(SolicitanteRequest request);

    @Mapping(target = "matricula", ignore = true)
    @Mapping(target = "senha", ignore = true)
    void updateEntity(SolicitanteAtualizacaoRequest request, @MappingTarget Solicitante solicitante);

    SolicitanteResponse toResponse(Solicitante solicitante);
}
