package br.com.lp2.trabalho.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "chamados_requisicao")
public class ChamadoRequisicao extends Chamado {

    @Column(nullable = false, length = 255)
    private String justificativa;

    @Column(nullable = false)
    private boolean aprovacaoCusto;

    @Override
    public String getTipo() {
        return "REQUISICAO";
    }

    @Override
    public int calcularPrazoHoras() {
        return switch (getUrgencia()) {
            case CRITICA -> 24;
            case ALTA -> 48;
            case MEDIA -> 72;
            case BAIXA -> 120;
        };
    }

    // Requisição só recebe peças depois de ter o custo aprovado
    @Override
    public boolean podeReceberPecas() {
        return aprovacaoCusto;
    }

}
