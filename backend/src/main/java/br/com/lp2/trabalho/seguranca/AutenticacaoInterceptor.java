package br.com.lp2.trabalho.seguranca;

import br.com.lp2.trabalho.service.AutenticacaoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AutenticacaoInterceptor implements HandlerInterceptor {

    public static final String ATRIBUTO_USUARIO = "usuarioAutenticado";
    private static final String PREFIXO_BEARER = "Bearer ";

    private final AutenticacaoService autenticacaoService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Requisições de pré-voo do CORS não chegam a um controller
        if (!(handler instanceof HandlerMethod metodo) || metodo.hasMethodAnnotation(Publico.class)) {
            return true;
        }

        UsuarioAutenticado usuario = autenticacaoService.autenticar(extrairToken(request));
        request.setAttribute(ATRIBUTO_USUARIO, usuario);

        PerfisPermitidos perfis = metodo.getMethodAnnotation(PerfisPermitidos.class);
        if (perfis == null) {
            perfis = AnnotatedElementUtils.findMergedAnnotation(metodo.getBeanType(), PerfisPermitidos.class);
        }
        if (perfis != null) {
            autenticacaoService.verificarPerfil(usuario, perfis.value());
        }
        return true;
    }

    private String extrairToken(HttpServletRequest request) {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO_BEARER)) {
            return null;
        }
        return cabecalho.substring(PREFIXO_BEARER.length()).trim();
    }
}
