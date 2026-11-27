package br.com.lp2.trabalho.seguranca;

import br.com.lp2.trabalho.exception.custom.SessaoInvalidaException;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class UsuarioAutenticadoResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(UsuarioAutenticado.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Object usuario = webRequest.getAttribute(AutenticacaoInterceptor.ATRIBUTO_USUARIO, RequestAttributes.SCOPE_REQUEST);
        if (usuario == null) {
            throw new SessaoInvalidaException("Faça login para continuar.");
        }
        return usuario;
    }
}
