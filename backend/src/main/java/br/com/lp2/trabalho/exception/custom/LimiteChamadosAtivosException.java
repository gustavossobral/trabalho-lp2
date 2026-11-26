package br.com.lp2.trabalho.exception.custom;

public class LimiteChamadosAtivosException extends RegraNegocioException {

    public LimiteChamadosAtivosException(String message) {
        super(message);
    }
}
