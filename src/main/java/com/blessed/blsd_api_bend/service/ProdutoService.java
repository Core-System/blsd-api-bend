package com.blessed.blsd_api_bend.service;

import com.blessed.blsd_api_bend.exception.produto.ProdutoAlreadyExistsException;
import com.blessed.blsd_api_bend.exception.produto.ProdutoNotFoundException;
import com.blessed.blsd_api_bend.model.entity.Produto;
import com.blessed.blsd_api_bend.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class ProdutoService implements ICrudService<Produto> {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }


    @Override
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Produto> listarPaginado(Pageable pageable) {
        return listarTodos(null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Produto> listarTodos(String busca, Pageable pageable) {
        return produtoRepository.buscar(normalizarBusca(busca), pageable);
    }

    private String normalizarBusca(String busca) {
        return busca == null || busca.isBlank() ? null : busca.trim();
    }

    @Override
    public Produto listarPorId(Long id) {
        return produtoRepository.findById(id).orElseThrow(()-> new ProdutoNotFoundException("Produto não encontrado"));
    }

    @Override
    @Transactional
    public Produto cadastrar(Produto req) {
        if(produtoRepository.existsByNome(req.getNome())){
        throw new ProdutoAlreadyExistsException("Produto já existente");
        }

    return produtoRepository.save(req);
    }

    @Override
    @Transactional
    public Produto atualizar(Long id, Produto req) {
        return produtoRepository.findByIdForUpdate(id).stream().
                map(p->{
                    p.setNome(req.getNome());
                    p.setPreco(req.getPreco());
                    return produtoRepository.save(p);
                }).findAny().orElseThrow(()-> new ProdutoNotFoundException("Produto não encontrado") );
    }

    @Override
    public void deletar(Long id) {
        Produto produto = listarPorId(id);
        produtoRepository.delete(produto);
    }
}
