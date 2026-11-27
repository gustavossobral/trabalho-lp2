package br.com.lp2.trabalho.dto.request;

import br.com.lp2.trabalho.model.enums.NivelUrgencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoIncidenteRequest(

        @NotBlank @Size(max = 150)
        String titulo,

        @NotNull
        NivelUrgencia urgencia,

        @NotBlank
        String matriculaSolicitante,

        @NotBlank
        String patrimonioEquipamento,

        @NotBlank @Size(max = 255)
        String sintomaCritico,

        @NotNull
        Boolean sistemaParado

) {
}
