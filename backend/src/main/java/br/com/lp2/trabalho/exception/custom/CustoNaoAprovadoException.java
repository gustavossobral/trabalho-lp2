package br.com.lp2.trabalho.exception.custom;

public class CustoNaoAprovadoException extends RegraNegocioException {

    public CustoNaoAprovadoException(String message) {
        super(message);
    }
}
