package com.blessed.blsd_api_bend.controller;


import com.blessed.blsd_api_bend.dto.servico.ServicoRequestDTO;
import com.blessed.blsd_api_bend.dto.servico.ServicoResponseDTO;
import com.blessed.blsd_api_bend.dto.servico.ConsumoServicoRequestDTO;
import com.blessed.blsd_api_bend.dto.servico.ConsumoServicoResponseDTO;
import com.blessed.blsd_api_bend.model.entity.Servico;
import com.blessed.blsd_api_bend.service.ServicoProdutoService;
import com.blessed.blsd_api_bend.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servico")
public class ServicoController {

    private final ServicoService servicoService;
    private final ServicoProdutoService servicoProdutoService;

    public ServicoController(ServicoService servicoService, ServicoProdutoService servicoProdutoService) {
        this.servicoService = servicoService;
        this.servicoProdutoService = servicoProdutoService;
    }



    @GetMapping
    public ResponseEntity<Page<ServicoResponseDTO>> listarServicos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.fromString(sort), "id")
        );

        return ResponseEntity.ok(servicoService.listarTodos(busca, categoria, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servico> listarPorId(@PathVariable Long id) {
        Servico servico = servicoService.listarPorId(id);
        return ResponseEntity.ok(servico);
    }

    @GetMapping("/{id}/consumos")
    @PreAuthorize("hasAnyAuthority('GESTOR', 'FUNCIONARIO')")
    public ResponseEntity<List<ConsumoServicoResponseDTO>> listarConsumos(@PathVariable Long id) {
        return ResponseEntity.ok(servicoProdutoService.listarConsumos(id));
    }

    @PutMapping("/{id}/consumos")
    @PreAuthorize("hasAuthority('GESTOR')")
    public ResponseEntity<List<ConsumoServicoResponseDTO>> substituirConsumos(
            @PathVariable Long id,
            @Valid @RequestBody ConsumoServicoRequestDTO request
    ) {
        return ResponseEntity.ok(servicoProdutoService.substituirConsumos(id, request));
    }

    @PostMapping
    public ResponseEntity<Servico> criarServico(@Valid @RequestBody ServicoRequestDTO servicoDTO) {
        Servico servicoCriado = new Servico();

        servicoCriado.setNome(servicoDTO.getNome());
        servicoCriado.setPreco(servicoDTO.getPreco());
        servicoCriado.setDuracao(servicoDTO.getDuracao());
        servicoCriado.setDescricao(servicoDTO.getDescricao());

        return ResponseEntity.status(201).body(servicoService.cadastrar(servicoCriado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarServico(@PathVariable Long id) {
        servicoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
