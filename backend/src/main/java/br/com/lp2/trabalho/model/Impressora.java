package br.com.lp2.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "impressoras")
public class Impressora extends Equipamento {

    @Column(nullable = false, length = 50)
    private String tipoToner;

    @Column(nullable = false)
    private boolean conexaoRede;

    public static final double TAXA_MAO_DE_OBRA = 50.0;

    public static final double ADICIONAL_REDE = 20.0;

    @Override
    public String getTipo() {
        return "IMPRESSORA";
    }

    @Override
    protected double calcularMaoDeObra() {
        return conexaoRede ? TAXA_MAO_DE_OBRA + ADICIONAL_REDE : TAXA_MAO_DE_OBRA;
    }

}
