package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.response.ItemPecaResponse;
import br.com.lp2.trabalho.dto.response.OrdemServicoResponse;
import br.com.lp2.trabalho.model.ItemPeca;
import br.com.lp2.trabalho.model.OrdemServico;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface OrdemServicoMapper {

    @Mapping(target = "numeroOS", source = "ordemServico.numeroOS")
    @Mapping(target = "chamadoId", source = "ordemServico.chamado.id")
    @Mapping(target = "matriculaTecnico", source = "ordemServico.tecnico.matricula")
    @Mapping(target = "pecasUtilizadas", source = "itens")
    OrdemServicoResponse toResponse(OrdemServico ordemServico, List<ItemPecaResponse> itens, boolean aberta);

    @Mapping(target = "codigoPeca", source = "item.peca.codigo")
    @Mapping(target = "nomePeca", source = "item.peca.nome")
    ItemPecaResponse toResponse(ItemPeca item, double subtotal);
}
