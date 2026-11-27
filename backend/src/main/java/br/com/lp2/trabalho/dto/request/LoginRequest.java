package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank
        String matricula,

        @NotBlank
        String senha

) {
}
