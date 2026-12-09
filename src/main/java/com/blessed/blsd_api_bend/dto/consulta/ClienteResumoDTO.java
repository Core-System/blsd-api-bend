package com.blessed.blsd_api_bend.dto.consulta;

public record ClienteResumoDTO(
        Long id,
        String nome,
        String email,
        String telefone,
        String urlFoto
) {
}
