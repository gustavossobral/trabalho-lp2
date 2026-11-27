package br.com.lp2.trabalho.dto.response;

import br.com.lp2.trabalho.model.enums.Perfil;

public record LoginResponse(

        String token,
        String matricula,
        String nome,
        Perfil perfil

) {
}
