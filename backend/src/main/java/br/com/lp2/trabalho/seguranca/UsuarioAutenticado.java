package br.com.lp2.trabalho.seguranca;

import br.com.lp2.trabalho.model.enums.Perfil;

public record UsuarioAutenticado(String matricula, String nome, Perfil perfil) {

    public boolean isTecnico() {
        return perfil == Perfil.TECNICO;
    }

    public boolean isSolicitante() {
        return perfil == Perfil.SOLICITANTE;
    }
}
