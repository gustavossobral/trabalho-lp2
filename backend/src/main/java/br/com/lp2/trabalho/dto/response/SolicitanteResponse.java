package br.com.lp2.trabalho.dto.response;

import br.com.lp2.trabalho.model.enums.Perfil;

public record SolicitanteResponse(

        String matricula,
        String nome,
        Perfil perfil,
        String setor,
        String ramal

) {
}
