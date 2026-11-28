package br.com.lp2.trabalho.model;

import br.com.lp2.trabalho.model.enums.NivelUrgencia;
import br.com.lp2.trabalho.model.enums.Perfil;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolimorfismoTest {

    private static ItemPeca item(int quantidade, double preco) {
        ItemPeca item = new ItemPeca();
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(preco);
        return item;
    }

    @Test
    void cadaTipoDeChamadoCalculaOProprioPrazo() {
        ChamadoIncidente incidente = new ChamadoIncidente();
        incidente.setUrgencia(NivelUrgencia.MEDIA);
        ChamadoRequisicao requisicao = new ChamadoRequisicao();
        requisicao.setUrgencia(NivelUrgencia.MEDIA);

        List<Chamado> chamados = List.of(incidente, requisicao);
        assertThat(chamados).extracting(Chamado::calcularPrazoHoras).containsExactly(8, 72);

        incidente.setSistemaParado(true);
        assertThat(incidente.calcularPrazoHoras()).isEqualTo(4);

        incidente.setDataAbertura(LocalDateTime.of(2026, 1, 1, 8, 0));
        assertThat(incidente.calcularDataLimite()).isEqualTo(LocalDateTime.of(2026, 1, 1, 12, 0));
    }

    @Test
    void requisicaoSoRecebePecasComCustoAprovado() {
        ChamadoRequisicao requisicao = new ChamadoRequisicao();
        assertThat(requisicao.podeReceberPecas()).isFalse();
        requisicao.setAprovacaoCusto(true);
        assertThat(requisicao.podeReceberPecas()).isTrue();
        assertThat(new ChamadoIncidente().podeReceberPecas()).isTrue();
    }

    @Test
    void cadaTipoDeEquipamentoCalculaOProprioCustoDeManutencao() {
        List<ItemPeca> pecas = List.of(item(2, 100.0));
        Computador computador = new Computador();
        Impressora impressoraLocal = new Impressora();
        Impressora impressoraRede = new Impressora();
        impressoraRede.setConexaoRede(true);

        List<Equipamento> equipamentos = List.of(computador, impressoraLocal, impressoraRede);
        assertThat(equipamentos).extracting(e -> e.calcularCustoManutencao(pecas))
                .containsExactly(280.0, 250.0, 270.0);

        computador.setEmGarantia(true);
        assertThat(computador.calcularCustoManutencao(pecas)).isZero();
    }

    @Test
    void cadaTipoDeUsuarioInformaOProprioPerfil() {
        List<Usuario> usuarios = List.of(new Solicitante(), new Tecnico());
        assertThat(usuarios).extracting(Usuario::getPerfil).containsExactly(Perfil.SOLICITANTE, Perfil.TECNICO);
    }
}
