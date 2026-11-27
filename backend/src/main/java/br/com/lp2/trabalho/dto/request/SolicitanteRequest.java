package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitanteRequest(

        @NotBlank @Size(max = 20)
        String matricula,

        @NotBlank @Size(max = 120)
        String nome,

        @NotBlank @Size(min = 6, max = 100)
        String senha,

        @NotBlank @Size(max = 80)
        String setor,

        @Size(max = 20)
        String ramal

) {
}
