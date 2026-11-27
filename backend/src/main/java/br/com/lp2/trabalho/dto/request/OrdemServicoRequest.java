package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotNull;

public record OrdemServicoRequest(

        @NotNull
        Integer chamadoId

) {
}
