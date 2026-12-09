package com.blessed.blsd_api_bend.repository;

import com.blessed.blsd_api_bend.model.entity.ServicoProduto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ServicoProdutoRepository extends JpaRepository<ServicoProduto, Long> {

    List<ServicoProduto> findByServicoId(Long servicoId);

    List<ServicoProduto> findByServicoIdIn(Collection<Long> servicoIds);

    void deleteByServicoId(Long servicoId);
}
