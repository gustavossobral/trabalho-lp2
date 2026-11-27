package br.com.lp2.trabalho.dto.response;

public record PecaReposicaoResponse(

        String codigo,
        String nome,
        double precoUnitario,
        int quantidadeEstoque

) {
}
