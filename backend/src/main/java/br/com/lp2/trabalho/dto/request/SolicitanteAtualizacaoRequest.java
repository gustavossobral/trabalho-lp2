package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitanteAtualizacaoRequest(

        @NotBlank @Size(max = 120)
        String nome,

        // Em branco mantém a senha atual
        @Size(min = 6, max = 100)
        String senha,

        @NotBlank @Size(max = 80)
        String setor,

        @Size(max = 20)
        String ramal

) {
}
