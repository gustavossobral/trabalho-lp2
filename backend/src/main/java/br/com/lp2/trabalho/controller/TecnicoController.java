package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.TecnicoAtualizacaoRequest;
import br.com.lp2.trabalho.dto.request.TecnicoRequest;
import br.com.lp2.trabalho.dto.response.ChamadoResponse;
import br.com.lp2.trabalho.dto.response.TecnicoResponse;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
import br.com.lp2.trabalho.seguranca.UsuarioAutenticado;
import br.com.lp2.trabalho.service.ChamadoService;
import br.com.lp2.trabalho.service.TecnicoService;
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
@RequestMapping("/tecnicos")
@RequiredArgsConstructor
@PerfisPermitidos(Perfil.TECNICO)
public class TecnicoController {

    private final TecnicoService tecnicoService;
    private final ChamadoService chamadoService;

    @PostMapping
    public ResponseEntity<TecnicoResponse> criar(@Valid @RequestBody TecnicoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tecnicoService.criar(request));
    }

    @GetMapping
    public ResponseEntity<List<TecnicoResponse>> listar() {
        return ResponseEntity.ok(tecnicoService.listar());
    }

    @GetMapping("/{matricula}")
    public ResponseEntity<TecnicoResponse> buscar(@PathVariable String matricula) {
        return ResponseEntity.ok(tecnicoService.buscar(matricula));
    }

    @GetMapping("/{matricula}/chamados")
    public ResponseEntity<List<ChamadoResponse>> listarChamados(@PathVariable String matricula) {
        return ResponseEntity.ok(chamadoService.listarPorTecnico(matricula));
    }

    @PutMapping("/{matricula}")
    public ResponseEntity<TecnicoResponse> atualizar(@PathVariable String matricula,
                                                     @Valid @RequestBody TecnicoAtualizacaoRequest request) {
        return ResponseEntity.ok(tecnicoService.atualizar(matricula, request));
    }

    @DeleteMapping("/{matricula}")
    public ResponseEntity<Void> remover(@PathVariable String matricula, UsuarioAutenticado usuario) {
        tecnicoService.remover(matricula, usuario.matricula());
        return ResponseEntity.noContent().build();
    }
}
