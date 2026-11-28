package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.ComputadorRequest;
import br.com.lp2.trabalho.dto.request.ImpressoraRequest;
import br.com.lp2.trabalho.dto.response.EquipamentoResponse;
import br.com.lp2.trabalho.service.EquipamentoService;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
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
@RequestMapping("/equipamentos")
@RequiredArgsConstructor
@PerfisPermitidos(Perfil.TECNICO)
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    @PostMapping("/computadores")
    public ResponseEntity<EquipamentoResponse> criarComputador(@Valid @RequestBody ComputadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipamentoService.criarComputador(request));
    }

    @PostMapping("/impressoras")
    public ResponseEntity<EquipamentoResponse> criarImpressora(@Valid @RequestBody ImpressoraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipamentoService.criarImpressora(request));
    }

    @GetMapping
    @PerfisPermitidos({Perfil.SOLICITANTE, Perfil.TECNICO})
    public ResponseEntity<List<EquipamentoResponse>> listar() {
        return ResponseEntity.ok(equipamentoService.listar());
    }

    @GetMapping("/{patrimonio}")
    @PerfisPermitidos({Perfil.SOLICITANTE, Perfil.TECNICO})
    public ResponseEntity<EquipamentoResponse> buscar(@PathVariable String patrimonio) {
        return ResponseEntity.ok(equipamentoService.buscar(patrimonio));
    }

    @PutMapping("/computadores/{patrimonio}")
    public ResponseEntity<EquipamentoResponse> atualizarComputador(@PathVariable String patrimonio,
                                                                   @Valid @RequestBody ComputadorRequest request) {
        return ResponseEntity.ok(equipamentoService.atualizarComputador(patrimonio, request));
    }

    @PutMapping("/impressoras/{patrimonio}")
    public ResponseEntity<EquipamentoResponse> atualizarImpressora(@PathVariable String patrimonio,
                                                                   @Valid @RequestBody ImpressoraRequest request) {
        return ResponseEntity.ok(equipamentoService.atualizarImpressora(patrimonio, request));
    }

    @DeleteMapping("/{patrimonio}")
    public ResponseEntity<Void> remover(@PathVariable String patrimonio) {
        equipamentoService.remover(patrimonio);
        return ResponseEntity.noContent().build();
    }
}
