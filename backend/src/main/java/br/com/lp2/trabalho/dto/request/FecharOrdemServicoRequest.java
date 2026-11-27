package br.com.lp2.trabalho.dto.request;

import jakarta.validation.constraints.Size;

public record FecharOrdemServicoRequest(

        @Size(max = 1000)
        String laudoTecnico

) {
}
