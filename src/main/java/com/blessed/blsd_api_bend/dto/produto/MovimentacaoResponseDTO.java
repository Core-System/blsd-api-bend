package com.blessed.blsd_api_bend.dto.produto;

import com.blessed.blsd_api_bend.model.entity.MovimentacaoATT;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.math.BigDecimal;

// MovimentacaoResponseDTO.java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovimentacaoResponseDTO {
    private Long id;
    private Long produtoId;
    private String nomeProduto;
    private MovimentacaoATT.TipoMovimentacao tipo;
    private BigDecimal quantidade;
    private LocalDateTime dataHora;
    private String observacao;
    private String unidadeMedida;
    private Long consultaId;
}