package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.AdicionarPecaRequest;
import br.com.lp2.trabalho.dto.request.FecharOrdemServicoRequest;
import br.com.lp2.trabalho.dto.request.OrdemServicoRequest;
import br.com.lp2.trabalho.dto.response.OrdemServicoResponse;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import br.com.lp2.trabalho.service.OrdemServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ordens-servico")
@RequiredArgsConstructor
@PerfisPermitidos(Perfil.TECNICO)
public class OrdemServicoController {

    private final OrdemServicoService ordemServicoService;

    @PostMapping
    public ResponseEntity<OrdemServicoResponse> gerar(@Valid @RequestBody OrdemServicoRequest request,
                                                      UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordemServicoService.gerar(request.chamadoId(), usuario));
    }

    @GetMapping
    public ResponseEntity<List<OrdemServicoResponse>> listar() {
        return ResponseEntity.ok(ordemServicoService.listar());
    }

    @GetMapping("/{numeroOS}")
    public ResponseEntity<OrdemServicoResponse> buscar(@PathVariable Integer numeroOS) {
        return ResponseEntity.ok(ordemServicoService.buscar(numeroOS));
    }

    @PostMapping("/{numeroOS}/pecas")
    public ResponseEntity<OrdemServicoResponse> adicionarPeca(@PathVariable Integer numeroOS,
                                                              @Valid @RequestBody AdicionarPecaRequest request,
                                                              UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ordemServicoService.adicionarPeca(numeroOS, request, usuario));
    }

    @PatchMapping("/{numeroOS}/fechar")
    public ResponseEntity<OrdemServicoResponse> fechar(@PathVariable Integer numeroOS,
                                                       @Valid @RequestBody FecharOrdemServicoRequest request,
                                                       UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ordemServicoService.fechar(numeroOS, request.laudoTecnico(), usuario));
    }
}
