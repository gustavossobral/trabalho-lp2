package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotNull;

public record MovimentacaoEstoqueRequest(

        @NotNull
        Integer quantidade

) {
}
