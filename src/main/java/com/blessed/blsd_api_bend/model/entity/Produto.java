package com.blessed.blsd_api_bend.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private BigDecimal preco;
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;
    @Column(name = "unidade_medida", nullable = false, length = 20)
    private String unidadeMedida = "UN";

    @OneToMany(mappedBy = "produto")
    @JsonIgnore
    private List<ServicoProduto> consumos = new ArrayList<>();

}
