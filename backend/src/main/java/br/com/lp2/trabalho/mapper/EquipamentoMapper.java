package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.request.ComputadorRequest;
import br.com.lp2.trabalho.dto.request.ImpressoraRequest;
import br.com.lp2.trabalho.dto.response.EquipamentoResponse;
import br.com.lp2.trabalho.model.Computador;
import br.com.lp2.trabalho.model.Impressora;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface EquipamentoMapper {

    Computador toEntity(ComputadorRequest request);

    Impressora toEntity(ImpressoraRequest request);

    @Mapping(target = "patrimonio", ignore = true)
    void updateEntity(ComputadorRequest request, @MappingTarget Computador computador);

    @Mapping(target = "patrimonio", ignore = true)
    void updateEntity(ImpressoraRequest request, @MappingTarget Impressora impressora);

    @Mapping(target = "tipoToner", ignore = true)
    @Mapping(target = "conexaoRede", ignore = true)
    EquipamentoResponse toResponse(Computador computador);

    @Mapping(target = "processador", ignore = true)
    @Mapping(target = "memoriaRamGb", ignore = true)
    @Mapping(target = "sistemaOperacional", ignore = true)
    EquipamentoResponse toResponse(Impressora impressora);
}
