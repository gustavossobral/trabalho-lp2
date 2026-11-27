package br.com.lp2.trabalho.seguranca;

import br.com.lp2.trabalho.model.enums.Perfil;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Sem esta anotação, qualquer usuário autenticado acessa o endpoint
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PerfisPermitidos {

    Perfil[] value();
}
