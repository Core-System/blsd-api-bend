package com.blessed.blsd_api_bend.controller;

import com.blessed.blsd_api_bend.config.AutenticacaoEntryPoint;
import com.blessed.blsd_api_bend.config.GerenciadorTokenJwt;
import com.blessed.blsd_api_bend.config.SecurityConfiguracao;
import com.blessed.blsd_api_bend.config.WebMvcTestCacheConfiguration;
import com.blessed.blsd_api_bend.dto.usuario.UsuarioDetalheDTO;
import com.blessed.blsd_api_bend.model.entity.Acesso;
import com.blessed.blsd_api_bend.model.entity.Funcionario;
import com.blessed.blsd_api_bend.model.enums.TiposAcessos;
import com.blessed.blsd_api_bend.service.AutenticacaoService;
import com.blessed.blsd_api_bend.service.FuncionarioService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = FuncionarioController.class, properties = "cors.allowed-origins=http://localhost")
@Import({SecurityConfiguracao.class, WebMvcTestCacheConfiguration.class})
class FuncionarioMeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FuncionarioService funcionarioService;

    @MockitoBean
    private AutenticacaoService autenticacaoService;

    @MockitoBean
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @MockitoBean
    private AutenticacaoEntryPoint autenticacaoEntryPoint;

    @ParameterizedTest
    @EnumSource(value = TiposAcessos.class, names = {"GESTOR", "FUNCIONARIO"})
    void retornaPerfilDoUsuarioAutenticado(TiposAcessos tipoAcesso) throws Exception {
        Funcionario funcionario = funcionario(42L, tipoAcesso);
        when(funcionarioService.listarPorId(42L)).thenReturn(funcionario);

        mockMvc.perform(get("/funcionario/me").with(autenticadoComo(tipoAcesso)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.email").value("perfil@empresa.com"))
                .andExpect(jsonPath("$.acesso.nome").value(tipoAcesso.name()));

        verify(funcionarioService).listarPorId(42L);
    }

    private RequestPostProcessor autenticadoComo(TiposAcessos tipoAcesso) {
        Funcionario usuario = funcionario(42L, tipoAcesso);
        UsuarioDetalheDTO principal = new UsuarioDetalheDTO(usuario);
        UsernamePasswordAuthenticationToken autenticacao =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority(tipoAcesso.name()))
                );
        return authentication(autenticacao);
    }

    private Funcionario funcionario(Long id, TiposAcessos tipoAcesso) {
        Acesso acesso = new Acesso();
        acesso.setNome(tipoAcesso);

        Funcionario funcionario = new Funcionario();
        funcionario.setId(id);
        funcionario.setNome("Perfil de teste");
        funcionario.setEmail("perfil@empresa.com");
        funcionario.setSenha("senha");
        funcionario.setAcesso(acesso);
        return funcionario;
    }
}
