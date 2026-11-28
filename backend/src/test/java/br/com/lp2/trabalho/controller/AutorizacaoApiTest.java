package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.SolicitanteRequest;
import br.com.lp2.trabalho.service.SolicitanteService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutorizacaoApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private SolicitanteService solicitanteService;

    @BeforeEach
    void setUp() {
        solicitanteService.criar(new SolicitanteRequest("S1", "Ana", "senha123", "Financeiro", null));
    }

    private String login(String matricula, String senha) throws Exception {
        String corpo = mvc.perform(post("/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricula\":\"" + matricula + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(corpo, "$.token");
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mvc.perform(get("/chamados")).andExpect(status().isUnauthorized());
        mvc.perform(get("/chamados").header("Authorization", "Bearer token-falso")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginInvalidoRetorna401() throws Exception {
        mvc.perform(post("/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricula\":\"S1\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void solicitanteNaoAcessaFuncoesDeTecnico() throws Exception {
        String token = login("S1", "senha123");

        mvc.perform(get("/usuarios/me").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("SOLICITANTE"));
        mvc.perform(get("/chamados").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/equipamentos").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/pecas").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(get("/ordens-servico").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(post("/equipamentos/impressoras").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void tecnicoInicialAcessaCadastros() throws Exception {
        String token = login("admin", "admin123");

        mvc.perform(get("/pecas").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/solicitantes").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(patch("/chamados/1/aprovar-custo").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(post("/chamados/1/aprovar-custo").header("Authorization", token)).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/nao-existe").header("Authorization", token)).andExpect(status().isNotFound());
    }
}
