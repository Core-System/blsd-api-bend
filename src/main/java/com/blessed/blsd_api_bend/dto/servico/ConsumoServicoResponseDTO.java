package com.blessed.blsd_api_bend.dto.servico;

import java.math.BigDecimal;

public record ConsumoServicoResponseDTO(
        Long produtoId,
        String nomeProduto,
        BigDecimal quantidade,
        String unidadeMedida
) {
}
