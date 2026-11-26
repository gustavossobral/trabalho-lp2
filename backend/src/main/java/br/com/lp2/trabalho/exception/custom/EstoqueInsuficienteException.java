package br.com.lp2.trabalho.exception.custom;

public class EstoqueInsuficienteException extends RegraNegocioException {

    public EstoqueInsuficienteException(String message) {
        super(message);
    }
}
