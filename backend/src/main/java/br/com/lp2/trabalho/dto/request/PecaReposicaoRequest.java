package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PecaReposicaoRequest(

        @NotBlank @Size(max = 30)
        String codigo,

        @NotBlank @Size(max = 120)
        String nome,

        @NotNull @Positive
        Double precoUnitario,

        @NotNull @PositiveOrZero
        Integer quantidadeEstoque

) {
}
