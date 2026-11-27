package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdicionarPecaRequest(

        @NotBlank
        String codigoPeca,

        @NotNull
        Integer quantidade

) {
}
