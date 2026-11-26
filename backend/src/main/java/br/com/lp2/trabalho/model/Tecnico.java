package br.com.lp2.trabalho.model;

import br.com.lp2.trabalho.model.enums.Perfil;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tecnicos")
public class Tecnico extends Usuario {

    @Column(nullable = false, length = 80)
    private String especialidade;

    @Column(nullable = false)
    private int chamadosAtivos;

    @Override
    public Perfil getPerfil() {
        return Perfil.TECNICO;
    }

}
