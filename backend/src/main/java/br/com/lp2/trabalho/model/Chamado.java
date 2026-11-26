package br.com.lp2.trabalho.model;

import br.com.lp2.trabalho.model.enums.NivelUrgencia;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "chamados")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusChamado status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NivelUrgencia urgencia;

    @Column(nullable = false)
    private LocalDateTime dataAbertura;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_matricula", nullable = false)
    private Solicitante solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_matricula")
    private Tecnico tecnico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipamento_patrimonio", nullable = false)
    private Equipamento equipamento;

    @OneToOne(mappedBy = "chamado", fetch = FetchType.LAZY)
    private OrdemServico ordemServico;

    public abstract String getTipo();

    public abstract int calcularPrazoHoras();

    public abstract boolean podeReceberPecas();

    public LocalDateTime calcularDataLimite() {
        return dataAbertura.plusHours(calcularPrazoHoras());
    }

}
