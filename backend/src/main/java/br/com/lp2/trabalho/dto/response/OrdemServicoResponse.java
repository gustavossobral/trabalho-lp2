package br.com.lp2.trabalho.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoResponse(

        Integer numeroOS,
        Integer chamadoId,
        String matriculaTecnico,
        boolean aberta,
        String laudoTecnico,
        double valorTotal,

        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime dataEncerramento,

        List<ItemPecaResponse> pecasUtilizadas

) {
}
