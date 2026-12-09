package com.blessed.blsd_api_bend.service;

import com.blessed.blsd_api_bend.dto.servico.ServicoResponseDTO;
import com.blessed.blsd_api_bend.exception.servico.ServicoAlreadyExistsException;
import com.blessed.blsd_api_bend.exception.servico.ServicoNotFoundException;
import com.blessed.blsd_api_bend.model.entity.Servico;
import com.blessed.blsd_api_bend.repository.ServicoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService implements ICrudService<Servico> {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<Servico> listarTodos() {
        return servicoRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "servicos",
            key = "#p0 + '|' + #p1 + '|' + #p2.pageNumber + '|' + #p2.pageSize + '|' + #p2.sort"
    )
    public Page<ServicoResponseDTO> listarTodos(String busca, String categoria, Pageable pageable) {
        return servicoRepository.buscar(normalizar(busca), normalizar(categoria), pageable)
                .map(this::toResponseDTO);
    }

    public Page<ServicoResponseDTO> listarTodos(Pageable pageable) {
        return servicoRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private ServicoResponseDTO toResponseDTO(Servico servico) {
        return new ServicoResponseDTO(
                servico.getId(),
                servico.getNome(),
                servico.getDescricao(),
                servico.getPreco(),
                servico.getDuracao(),
                servico.getCategoria(),
                servico.getImgUrl()
        );
    }

    @Override
    public Servico listarPorId(Long id) {
        return servicoRepository.findById(id).orElseThrow(()-> new ServicoNotFoundException("Servico não encontrado"));
    }

    @Override
    @CacheEvict(cacheNames = "servicos", allEntries = true)
    public Servico cadastrar(Servico req) {
        if(servicoRepository.existsByNome(req.getNome())){
            throw new ServicoAlreadyExistsException("Servico já existente");
        }

        return servicoRepository.save(req);
    }

    @Override
    @CacheEvict(cacheNames = "servicos", allEntries = true)
    public Servico atualizar(Long id, Servico req) {
        return servicoRepository.findById(id).stream().
                map(p->{
                    p.setNome(req.getNome());
                    p.setPreco(req.getPreco());
                    p.setDescricao(req.getDescricao());
                    p.setDuracao(req.getDuracao());
                    p.setCategoria(req.getCategoria());
                    p.setImgUrl(req.getImgUrl());
                    return servicoRepository.save(p);
                }).findAny().orElseThrow(()-> new ServicoNotFoundException("Servico não encontrado") );
    }

    /*    @Override
        public Servico atualizar(Long id, Servico req) {
            return servicoRepository.findById(id).stream().
                    map(p->{
                        p.setNome(p.getNome());
                        p.setPreco(p.getPreco());
                        p.setQuantidade(p.getQuantidade());
                        return servicoRepository.save(p);
                    }).findAny().orElseThrow(()-> new ServicoNotFoundException("Servico não encontrado") );
        }
    */
    @Override
    @CacheEvict(cacheNames = "servicos", allEntries = true)
    public void deletar(Long id) {
        Servico servico = listarPorId(id);
        servicoRepository.delete(servico);
    }
}
