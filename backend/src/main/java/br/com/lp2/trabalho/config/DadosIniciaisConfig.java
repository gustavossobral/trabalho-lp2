package br.com.lp2.trabalho.config;

import br.com.lp2.trabalho.dto.request.TecnicoRequest;
import br.com.lp2.trabalho.service.TecnicoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DadosIniciaisConfig {

    @Bean
    public CommandLineRunner criarTecnicoInicial(TecnicoService tecnicoService,
                                                 @Value("${app.tecnico-inicial.matricula:admin}") String matricula,
                                                 @Value("${app.tecnico-inicial.senha:admin123}") String senha) {
        return args -> tecnicoService.criarTecnicoInicialSeNecessario(
                new TecnicoRequest(matricula, "Administrador", senha, "Suporte geral"));
    }
}
