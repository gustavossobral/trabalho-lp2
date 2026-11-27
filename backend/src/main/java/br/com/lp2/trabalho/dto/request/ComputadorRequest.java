package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ComputadorRequest(

        @NotBlank @Size(max = 30)
        String patrimonio,

        @NotBlank @Size(max = 100)
        String modelo,

        @NotBlank @Size(max = 80)
        String setorLocalizacao,

        @NotNull
        Boolean emGarantia,

        @NotBlank @Size(max = 80)
        String processador,

        @NotNull @Positive
        Integer memoriaRamGb,

        @NotBlank @Size(max = 80)
        String sistemaOperacional

) {
}
