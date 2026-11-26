package br.com.lp2.trabalho.exception.custom;

public class TransicaoStatusInvalidaException extends RegraNegocioException {

    public TransicaoStatusInvalidaException(String message) {
        super(message);
    }
}
