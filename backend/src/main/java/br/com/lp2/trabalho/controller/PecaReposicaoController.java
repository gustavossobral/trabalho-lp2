package br.com.lp2.trabalho.controller;

import br.com.lp2.trabalho.dto.request.MovimentacaoEstoqueRequest;
import br.com.lp2.trabalho.dto.request.PecaReposicaoRequest;
import br.com.lp2.trabalho.dto.response.PecaReposicaoResponse;
import br.com.lp2.trabalho.service.PecaReposicaoService;
import br.com.lp2.trabalho.model.enums.Perfil;
import br.com.lp2.trabalho.seguranca.PerfisPermitidos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pecas")
@RequiredArgsConstructor
@PerfisPermitidos(Perfil.TECNICO)
public class PecaReposicaoController {

    private final PecaReposicaoService pecaService;

    @PostMapping
    public ResponseEntity<PecaReposicaoResponse> criar(@Valid @RequestBody PecaReposicaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pecaService.criar(request));
    }

    @GetMapping
    public ResponseEntity<List<PecaReposicaoResponse>> listar() {
        return ResponseEntity.ok(pecaService.listar());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<PecaReposicaoResponse> buscar(@PathVariable String codigo) {
        return ResponseEntity.ok(pecaService.buscar(codigo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<PecaReposicaoResponse> atualizar(@PathVariable String codigo,
                                                           @Valid @RequestBody PecaReposicaoRequest request) {
        return ResponseEntity.ok(pecaService.atualizar(codigo, request));
    }

    @PatchMapping("/{codigo}/repor-estoque")
    public ResponseEntity<PecaReposicaoResponse> reporEstoque(@PathVariable String codigo,
                                                              @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return ResponseEntity.ok(pecaService.reporEstoque(codigo, request.quantidade()));
    }

    @PatchMapping("/{codigo}/baixar-estoque")
    public ResponseEntity<PecaReposicaoResponse> baixarEstoque(@PathVariable String codigo,
                                                               @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return ResponseEntity.ok(pecaService.baixarEstoque(codigo, request.quantidade()));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> remover(@PathVariable String codigo) {
        pecaService.remover(codigo);
        return ResponseEntity.noContent().build();
    }
}
