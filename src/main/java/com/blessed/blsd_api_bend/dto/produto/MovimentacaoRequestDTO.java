package com.blessed.blsd_api_bend.dto.produto;

import com.blessed.blsd_api_bend.model.entity.MovimentacaoATT;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Digits;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// MovimentacaoRequestDTO.java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovimentacaoRequestDTO {
    @NotNull
    @Positive
    private Long produtoId;
    @NotNull
    private MovimentacaoATT.TipoMovimentacao tipo;
    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    @Digits(integer = 9, fraction = 3)
    private BigDecimal quantidade;
    private String observacao;
}

