package com.blessed.blsd_api_bend.repository;

import com.blessed.blsd_api_bend.model.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto,Long> {

    Boolean existsByNome(String nome);

    String findByNome(String nome);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produto p WHERE p.id IN :ids ORDER BY p.id")
    List<Produto> findByIdInForUpdate(@Param("ids") Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Produto p WHERE p.id = :id")
    java.util.Optional<Produto> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT p FROM Produto p
            WHERE :busca IS NULL
               OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :busca, '%'))
            """)
    Page<Produto> buscar(@Param("busca") String busca, Pageable pageable);
}
