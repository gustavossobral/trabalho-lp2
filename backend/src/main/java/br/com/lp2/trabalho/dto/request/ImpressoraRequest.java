package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ImpressoraRequest(

        @NotBlank @Size(max = 30)
        String patrimonio,

        @NotBlank @Size(max = 100)
        String modelo,

        @NotBlank @Size(max = 80)
        String setorLocalizacao,

        @NotNull
        Boolean emGarantia,

        @NotBlank @Size(max = 50)
        String tipoToner,

        @NotNull
        Boolean conexaoRede

) {
}
