package br.com.lp2.trabalho.exception.custom;

public class SessaoInvalidaException extends RuntimeException {

    public SessaoInvalidaException(String message) {
        super(message);
    }
}
