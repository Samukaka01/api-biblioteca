package com.biblioteca.api.controllers;

import com.biblioteca.api.dto.requests.LivroRequest;
import com.biblioteca.api.dto.responses.LivroResponse;
import com.biblioteca.api.services.LivroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @GetMapping
    public PagedModel<LivroResponse> listar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Boolean disponivel,
            @PageableDefault(size = 10, sort = "titulo") Pageable pageable) {
        return new PagedModel<>(livroService.listar(titulo, autor, categoriaId, disponivel, pageable));
    }

    @GetMapping("/{id}")
    public LivroResponse getById(@PathVariable Long id) {
        return livroService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<LivroResponse> criar(@Valid @RequestBody LivroRequest livroRequest) {
        LivroResponse criado = livroService.criar(livroRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LivroResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LivroRequest livroRequest) {
        return ResponseEntity.ok(livroService.atualizar(id, livroRequest));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        livroService.remover(id);
    }
}