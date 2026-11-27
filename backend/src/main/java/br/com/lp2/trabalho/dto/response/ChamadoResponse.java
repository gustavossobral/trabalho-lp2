package br.com.lp2.trabalho.dto.response;

import br.com.lp2.trabalho.model.enums.NivelUrgencia;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChamadoResponse(

        Integer id,
        String tipo,
        String titulo,
        StatusChamado status,
        NivelUrgencia urgencia,

        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime dataAbertura,

        Integer prazoHoras,

        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime dataLimite,

        String matriculaSolicitante,
        String nomeSolicitante,
        String matriculaTecnico,
        String nomeTecnico,
        String patrimonioEquipamento,
        Integer numeroOrdemServico,

        // Incidente
        String sintomaCritico,
        Boolean sistemaParado,

        // Requisição
        String justificativa,
        Boolean aprovacaoCusto

) {
}
