package br.com.lp2.trabalho.dto.response;

import br.com.lp2.trabalho.model.enums.Perfil;

public record TecnicoResponse(

        String matricula,
        String nome,
        Perfil perfil,
        String especialidade,
        int chamadosAtivos

) {
}
