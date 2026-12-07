package com.blessed.blsd_api_bend.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "servico_produto",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_servico_produto",
                columnNames = {"servico_id", "produto_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class ServicoProduto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    @JsonIgnore
    private Servico servico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    @JsonIgnore
    private Produto produto;

    @Column(name = "quantidade_por_servico", precision = 12, scale = 3)
    private BigDecimal quantidadePorServico;
}
