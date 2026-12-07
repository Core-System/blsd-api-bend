package com.blessed.blsd_api_bend.service;

import com.blessed.blsd_api_bend.dto.produto.MovimentacaoRequestDTO;
import com.blessed.blsd_api_bend.exception.estoque.EstoqueInsuficienteException;
import com.blessed.blsd_api_bend.exception.estoque.EstoqueJaMovimentadoException;
import com.blessed.blsd_api_bend.exception.estoque.ProdutoNotFoundException;
import com.blessed.blsd_api_bend.model.entity.MovimentacaoATT;
import com.blessed.blsd_api_bend.model.entity.Produto;
import com.blessed.blsd_api_bend.model.entity.Consulta;
import com.blessed.blsd_api_bend.model.entity.ServicoProduto;
import com.blessed.blsd_api_bend.repository.MovimentacaoRepositoryATT;
import com.blessed.blsd_api_bend.repository.ProdutoRepository;
import com.blessed.blsd_api_bend.repository.ServicoRepository;
import com.blessed.blsd_api_bend.repository.ServicoProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepositoryATT movimentacaoRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoRepository servicoRepository;
    private final ServicoProdutoRepository servicoProdutoRepository;

    public MovimentacaoService(MovimentacaoRepositoryATT movimentacaoRepository,
                               ProdutoRepository produtoRepository,
                               ServicoRepository servicoRepository,
                               ServicoProdutoRepository servicoProdutoRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.produtoRepository = produtoRepository;
        this.servicoRepository = servicoRepository;
        this.servicoProdutoRepository = servicoProdutoRepository;
    }

    @Transactional
    public MovimentacaoATT registrar(MovimentacaoRequestDTO dto) {
        if (dto.getQuantidade() == null || dto.getQuantidade().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (dto.getTipo() == null) {
            throw new IllegalArgumentException("Informe o tipo de movimentação.");
        }

        Produto produto = produtoRepository.findByIdForUpdate(dto.getProdutoId())
                .orElseThrow(() -> new ProdutoNotFoundException("Produto não encontrado"));

        if (dto.getTipo() == MovimentacaoATT.TipoMovimentacao.ENTRADA) {
            produto.setQuantidade(produto.getQuantidade().add(dto.getQuantidade()));
        } else {
            if (produto.getQuantidade().compareTo(dto.getQuantidade()) < 0) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para " + produto.getNome()
                                + ". Disponível: " + produto.getQuantidade() + " " + produto.getUnidadeMedida() + "."
                );
            }
            produto.setQuantidade(produto.getQuantidade().subtract(dto.getQuantidade()));
        }
        produtoRepository.save(produto);

        MovimentacaoATT mov = new MovimentacaoATT();
        mov.setProduto(produto);
        mov.setTipo(dto.getTipo());
        mov.setQuantidade(dto.getQuantidade());
        mov.setObservacao(dto.getObservacao());
        mov.setDataHora(LocalDateTime.now());

        return movimentacaoRepository.save(mov);
    }

    @Transactional
    public void consumirPorConsulta(Consulta consulta) {
        if (consulta.getServicos() == null) {
            throw new IllegalArgumentException("A consulta não possui serviços para calcular o consumo.");
        }
        List<Long> servicoIds = consulta.getServicos().stream()
                .map(servico -> servico.getId())
                .toList();
        if (servicoIds.isEmpty()) {
            throw new IllegalArgumentException("A consulta não possui serviços para calcular o consumo.");
        }

        for (Long servicoId : servicoIds.stream().distinct().sorted().toList()) {
            servicoRepository.findByIdForUpdate(servicoId)
                    .orElseThrow(() -> new IllegalArgumentException("Serviço da consulta não encontrado."));
        }

        List<ServicoProduto> receitas = servicoProdutoRepository.findByServicoIdIn(servicoIds);
        Set<Long> servicosConfigurados = receitas.stream()
                .filter(receita -> receita.getQuantidadePorServico() != null)
                .map(receita -> receita.getServico().getId())
                .collect(Collectors.toSet());
        if (!servicosConfigurados.containsAll(servicoIds)
                || receitas.stream().anyMatch(receita -> receita.getQuantidadePorServico() == null)) {
            throw new IllegalArgumentException(
                    "Configure o consumo de estoque de todos os serviços antes de concluir a consulta."
            );
        }

        Map<Long, BigDecimal> quantidadesPorProduto = new HashMap<>();
        for (ServicoProduto receita : receitas) {
            quantidadesPorProduto.merge(
                    receita.getProduto().getId(),
                    receita.getQuantidadePorServico(),
                    BigDecimal::add
            );
        }

        List<Long> produtoIds = quantidadesPorProduto.keySet().stream().sorted().toList();
        List<Produto> produtos = produtoRepository.findByIdInForUpdate(produtoIds);
        Map<Long, Produto> produtosPorId = new HashMap<>();
        for (Produto produto : produtos) {
            produtosPorId.put(produto.getId(), produto);
        }

        List<MovimentacaoATT> movimentacoes = new ArrayList<>();
        for (Long produtoId : produtoIds) {
            Produto produto = produtosPorId.get(produtoId);
            if (produto == null) {
                throw new ProdutoNotFoundException("Produto da receita não encontrado.");
            }
            if (movimentacaoRepository.existsByConsulta_IdAndProduto_Id(consulta.getId(), produtoId)) {
                throw new EstoqueJaMovimentadoException("O estoque desta consulta já foi movimentado.");
            }

            BigDecimal quantidadeNecessaria = quantidadesPorProduto.get(produtoId);
            if (produto.getQuantidade().compareTo(quantidadeNecessaria) < 0) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para " + produto.getNome()
                                + ". Necessário: " + quantidadeNecessaria + " " + produto.getUnidadeMedida()
                                + "; disponível: " + produto.getQuantidade() + " " + produto.getUnidadeMedida() + "."
                );
            }

            produto.setQuantidade(produto.getQuantidade().subtract(quantidadeNecessaria));
            MovimentacaoATT movimentacao = new MovimentacaoATT();
            movimentacao.setProduto(produto);
            movimentacao.setConsulta(consulta);
            movimentacao.setTipo(MovimentacaoATT.TipoMovimentacao.SAIDA);
            movimentacao.setQuantidade(quantidadeNecessaria);
            movimentacao.setDataHora(LocalDateTime.now());
            movimentacao.setObservacao("Consumo automático da consulta #" + consulta.getId());
            movimentacoes.add(movimentacao);
        }

        produtoRepository.saveAll(produtos);
        movimentacaoRepository.saveAll(movimentacoes);
    }

    public List<MovimentacaoATT> listarUltimas() {
        return movimentacaoRepository.findTop10ByOrderByDataHoraDesc();
    }
}