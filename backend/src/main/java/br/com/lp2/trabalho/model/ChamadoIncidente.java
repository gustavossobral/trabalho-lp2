package br.com.lp2.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "chamados_incidente")
public class ChamadoIncidente extends Chamado {

    @Column(nullable = false, length = 255)
    private String sintomaCritico;

    @Column(nullable = false)
    private boolean sistemaParado;

    @Override
    public String getTipo() {
        return "INCIDENTE";
    }

    @Override
    public int calcularPrazoHoras() {
        int prazo = switch (getUrgencia()) {
            case CRITICA -> 2;
            case ALTA -> 4;
            case MEDIA -> 8;
            case BAIXA -> 24;
        };
        // Sistema parado reduz o prazo pela metade
        return sistemaParado ? Math.max(1, prazo / 2) : prazo;
    }

    @Override
    public boolean podeReceberPecas() {
        return true;
    }

}
