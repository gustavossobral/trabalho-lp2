package br.com.lp2.trabalho.dto.response;

public record ItemPecaResponse(

        String codigoPeca,
        String nomePeca,
        int quantidade,
        double precoUnitario,
        double subtotal

) {
}
