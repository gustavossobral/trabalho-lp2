package br.com.lp2.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "computadores")
public class Computador extends Equipamento {

    @Column(nullable = false, length = 80)
    private String processador;

    @Column(nullable = false)
    private int memoriaRamGb;

    @Column(nullable = false, length = 80)
    private String sistemaOperacional;

    public static final double TAXA_MAO_DE_OBRA = 80.0;

    @Override
    public String getTipo() {
        return "COMPUTADOR";
    }

    @Override
    protected double calcularMaoDeObra() {
        return TAXA_MAO_DE_OBRA;
    }

}
