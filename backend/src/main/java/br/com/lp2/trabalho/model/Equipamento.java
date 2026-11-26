package br.com.lp2.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "equipamentos")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Equipamento {

    @Id
    @Column(length = 30)
    private String patrimonio;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Column(nullable = false, length = 80)
    private String setorLocalizacao;

    @Column(nullable = false)
    private boolean emGarantia;

    public abstract String getTipo();

    protected abstract double calcularMaoDeObra();

    public double calcularCustoManutencao(List<ItemPeca> pecas) {
        // Em garantia o custo é do fabricante
        if (isEmGarantia()) {
            return 0.0;
        }
        double custoPecas = pecas.stream().mapToDouble(ItemPeca::calcularSubtotal).sum();
        return custoPecas + calcularMaoDeObra();
    }

}
