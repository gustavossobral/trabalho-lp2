package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.SolicitanteAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.SolicitanteRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.dto.response.SolicitanteResponse;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import br.com.lp2.trabalho.service.ChamadoService;
import br.com.lp2.trabalho.service.SolicitanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/solicitantes")
@RequiredArgsConstructor
public class SolicitanteController {

    private final SolicitanteService solicitanteService;
    private final ChamadoService chamadoService;

    @PostMapping
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<SolicitanteResponse> criar(@Valid @RequestBody SolicitanteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitanteService.criar(request));
    }

    @GetMapping
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<List<SolicitanteResponse>> listar() {
        return ResponseEntity.ok(solicitanteService.listar());
    }

    @GetMapping("/{matricula}")
    public ResponseEntity<SolicitanteResponse> buscar(@PathVariable String matricula, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(solicitanteService.buscar(matricula, usuario));
    }

    @GetMapping("/{matricula}/chamados")
    public ResponseEntity<List<ChamadoResponse>> listarChamados(@PathVariable String matricula, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.listarPorSolicitante(matricula, usuario));
    }

    @PutMapping("/{matricula}")
    public ResponseEntity<SolicitanteResponse> atualizar(@PathVariable String matricula,
                                                         @Valid @RequestBody SolicitanteAtualizacaoRequest request,
                                                         UsuarioAutenticado usuario) {
        return ResponseEntity.ok(solicitanteService.atualizar(matricula, request, usuario));
    }

    @DeleteMapping("/{matricula}")
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<Void> remover(@PathVariable String matricula) {
        solicitanteService.remover(matricula);
        return ResponseEntity.noContent().build();
    }
}
