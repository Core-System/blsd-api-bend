package com.blessed.blsd_api_bend.controller;

import com.blessed.blsd_api_bend.config.GerenciadorTokenJwt;
import com.blessed.blsd_api_bend.config.AutenticacaoEntryPoint;
import com.blessed.blsd_api_bend.config.SecurityConfiguracao;
import com.blessed.blsd_api_bend.config.WebMvcTestCacheConfiguration;
import com.blessed.blsd_api_bend.dto.avaliacao.AvaliacaoResponseDTO;
import com.blessed.blsd_api_bend.service.AutenticacaoService;
import com.blessed.blsd_api_bend.service.AvaliacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = AvaliacaoController.class, properties = "cors.allowed-origins=http://localhost")
@Import({SecurityConfiguracao.class, WebMvcTestCacheConfiguration.class})
class AvaliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoService avaliacaoService;

    @MockitoBean
    private AutenticacaoService autenticacaoService;

    @MockitoBean
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @MockitoBean
    private AutenticacaoEntryPoint autenticacaoEntryPoint;

    @Test
    void listarAvaliacoesPermiteVisitantesSemAutenticacao() throws Exception {
        when(avaliacaoService.listarTodos()).thenReturn(List.of(
                new AvaliacaoResponseDTO(5, "Atendimento muito cuidadoso.", "Ana Martins", null,
                        List.of("Limpeza de Pele"), true)
        ));

        mockMvc.perform(get("/avaliacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao").value("Atendimento muito cuidadoso."))
                .andExpect(jsonPath("$[0].demonstracao").value(true));
    }
}
