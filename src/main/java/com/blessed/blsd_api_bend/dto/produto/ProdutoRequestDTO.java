package com.blessed.blsd_api_bend.dto.produto;

import jakarta.validation.constraints.Digits;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProdutoRequestDTO {


    @NotBlank
    private String nome;
    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal preco;
    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 9, fraction = 3)
    private BigDecimal quantidade;
    @NotBlank
    private String unidadeMedida;
}
