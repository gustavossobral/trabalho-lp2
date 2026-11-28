package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.ChamadoIncidenteRequest;
import br.com.lp2.trabalho.dto.request.ChamadoRequisicaoRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import br.com.lp2.trabalho.service.ChamadoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chamados")
@RequiredArgsConstructor
public class ChamadoController {

    private final ChamadoService chamadoService;

    @PostMapping("/incidentes")
    public ResponseEntity<ChamadoResponse> abrirIncidente(@Valid @RequestBody ChamadoIncidenteRequest request,
                                                          UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chamadoService.abrirIncidente(request, usuario));
    }

    @PostMapping("/requisicoes")
    public ResponseEntity<ChamadoResponse> abrirRequisicao(@Valid @RequestBody ChamadoRequisicaoRequest request,
                                                           UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chamadoService.abrirRequisicao(request, usuario));
    }

    @GetMapping
    public ResponseEntity<List<ChamadoResponse>> listar(@RequestParam(required = false) StatusChamado status,
                                                        UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.listar(status, usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponse> buscar(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.buscar(id, usuario));
    }

    @PatchMapping("/{id}/assumir")
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<ChamadoResponse> assumir(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.assumir(id, usuario));
    }

    @PatchMapping("/{id}/aguardar-peca")
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<ChamadoResponse> aguardarPeca(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.aguardarPeca(id, usuario));
    }

    @PatchMapping("/{id}/retomar")
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<ChamadoResponse> retomar(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.retomarAtendimento(id, usuario));
    }

    @PatchMapping("/{id}/concluir")
    @PerfisPermitidos(Perfil.TECNICO)
    public ResponseEntity<ChamadoResponse> concluir(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.concluir(id, usuario));
    }

    @PatchMapping("/{id}/aprovar-custo")
    @PerfisPermitidos(Perfil.SOLICITANTE)
    public ResponseEntity<ChamadoResponse> aprovarCusto(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.aprovarCusto(id, usuario));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ChamadoResponse> cancelar(@PathVariable Integer id, UsuarioAutenticado usuario) {
        return ResponseEntity.ok(chamadoService.cancelar(id, usuario));
    }
}
