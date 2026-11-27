package br.com.lp2.trabalho.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EquipamentoResponse(

        String tipo,
        String patrimonio,
        String modelo,
        String setorLocalizacao,
        Boolean emGarantia,

        // Computador
        String processador,
        Integer memoriaRamGb,
        String sistemaOperacional,

        // Impressora
        String tipoToner,
        Boolean conexaoRede

) {
}
