package com.blessed.blsd_api_bend.dto.servico;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ConsumoServicoRequestDTO {

    @NotEmpty
    private List<@Valid ConsumoServicoItemRequestDTO> consumos;
}
