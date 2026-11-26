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
@Table(name = "solicitantes")
public class Solicitante extends Usuario {

    @Column(nullable = false, length = 80)
    private String setor;

    @Column(length = 20)
    private String ramal;

    @Override
    public Perfil getPerfil() {
        return Perfil.SOLICITANTE;
    }
}
