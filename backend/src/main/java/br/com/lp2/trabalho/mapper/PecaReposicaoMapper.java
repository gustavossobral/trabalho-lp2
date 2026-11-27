package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.request.PecaReposicaoRequest;
import br.com.lp2.trabalho.dto.response.PecaReposicaoResponse;
import br.com.lp2.trabalho.model.PecaReposicao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface PecaReposicaoMapper {

    PecaReposicao toEntity(PecaReposicaoRequest request);

    @Mapping(target = "codigo", ignore = true)
    @Mapping(target = "quantidadeEstoque", ignore = true)
    void updateEntity(PecaReposicaoRequest request, @MappingTarget PecaReposicao peca);

    PecaReposicaoResponse toResponse(PecaReposicao peca);
}
