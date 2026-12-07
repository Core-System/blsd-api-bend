package com.blessed.blsd_api_bend.service;

import com.blessed.blsd_api_bend.dto.servico.ConsumoServicoItemRequestDTO;
import com.blessed.blsd_api_bend.dto.servico.ConsumoServicoRequestDTO;
import com.blessed.blsd_api_bend.dto.servico.ConsumoServicoResponseDTO;
import com.blessed.blsd_api_bend.exception.produto.ProdutoNotFoundException;
import com.blessed.blsd_api_bend.exception.servico.ServicoNotFoundException;
import com.blessed.blsd_api_bend.model.entity.Produto;
import com.blessed.blsd_api_bend.model.entity.Servico;
import com.blessed.blsd_api_bend.model.entity.ServicoProduto;
import com.blessed.blsd_api_bend.repository.ProdutoRepository;
import com.blessed.blsd_api_bend.repository.ServicoProdutoRepository;
import com.blessed.blsd_api_bend.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ServicoProdutoService {

    private final ServicoRepository servicoRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoProdutoRepository servicoProdutoRepository;

    public ServicoProdutoService(
            ServicoRepository servicoRepository,
            ProdutoRepository produtoRepository,
            ServicoProdutoRepository servicoProdutoRepository
    ) {
        this.servicoRepository = servicoRepository;
        this.produtoRepository = produtoRepository;
        this.servicoProdutoRepository = servicoProdutoRepository;
    }

    @Transactional(readOnly = true)
    public List<ConsumoServicoResponseDTO> listarConsumos(Long servicoId) {
        validarServico(servicoId);
        return servicoProdutoRepository.findByServicoId(servicoId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<ConsumoServicoResponseDTO> substituirConsumos(Long servicoId, ConsumoServicoRequestDTO request) {
        Servico servico = servicoRepository.findByIdForUpdate(servicoId)
                .orElseThrow(() -> new ServicoNotFoundException("Serviço não encontrado."));
        Set<Long> produtoIds = new HashSet<>();
        for (ConsumoServicoItemRequestDTO consumo : request.getConsumos()) {
            if (!produtoIds.add(consumo.getProdutoId())) {
                throw new IllegalArgumentException("Cada produto pode aparecer apenas uma vez na receita do serviço.");
            }
        }

        Map<Long, Produto> produtos = produtoRepository.findAllById(produtoIds).stream()
                .collect(Collectors.toMap(Produto::getId, Function.identity()));
        if (produtos.size() != produtoIds.size()) {
            throw new ProdutoNotFoundException("Um ou mais produtos da receita não foram encontrados.");
        }

        servicoProdutoRepository.deleteAll(servicoProdutoRepository.findByServicoId(servicoId));

        List<ServicoProduto> consumos = request.getConsumos().stream()
                .map(item -> {
                    ServicoProduto consumo = new ServicoProduto();
                    consumo.setServico(servico);
                    consumo.setProduto(produtos.get(item.getProdutoId()));
                    consumo.setQuantidadePorServico(item.getQuantidade());
                    return consumo;
                })
                .toList();

        return servicoProdutoRepository.saveAll(consumos).stream()
                .map(this::toResponse)
                .toList();
    }

    private Servico validarServico(Long servicoId) {
        return servicoRepository.findById(servicoId)
                .orElseThrow(() -> new ServicoNotFoundException("Serviço não encontrado."));
    }

    private ConsumoServicoResponseDTO toResponse(ServicoProduto consumo) {
        Produto produto = consumo.getProduto();
        return new ConsumoServicoResponseDTO(
                produto.getId(),
                produto.getNome(),
                consumo.getQuantidadePorServico(),
                produto.getUnidadeMedida()
        );
    }
}
