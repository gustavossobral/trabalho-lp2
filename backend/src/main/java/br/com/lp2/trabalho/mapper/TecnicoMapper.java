package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.request.TecnicoAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.TecnicoRequest;
import br.com.lp2.trabalho.dto.response.TecnicoResponse;
import br.com.lp2.trabalho.model.Tecnico;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface TecnicoMapper {

    @Mapping(target = "chamadosAtivos", ignore = true)
    Tecnico toEntity(TecnicoRequest request);

    @Mapping(target = "matricula", ignore = true)
    @Mapping(target = "senha", ignore = true)
    @Mapping(target = "chamadosAtivos", ignore = true)
    void updateEntity(TecnicoAtualizacaoRequest request, @MappingTarget Tecnico tecnico);

    TecnicoResponse toResponse(Tecnico tecnico);
}
