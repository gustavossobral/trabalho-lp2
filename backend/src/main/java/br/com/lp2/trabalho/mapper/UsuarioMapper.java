package br.com.lp2.trabalho.mapper;

import br.com.lp2.trabalho.dto.response.UsuarioResponse;
import br.com.lp2.trabalho.model.Usuario;
import org.mapstruct.Mapper;

@Mapper
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);
}
