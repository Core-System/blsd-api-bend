package com.blessed.blsd_api_bend.service;

import com.blessed.blsd_api_bend.dto.produto.MovimentacaoRequestDTO;
import com.blessed.blsd_api_bend.model.entity.MovimentacaoATT;
import com.blessed.blsd_api_bend.model.entity.Produto;
import com.blessed.blsd_api_bend.model.entity.Consulta;
import com.blessed.blsd_api_bend.model.entity.Servico;
import com.blessed.blsd_api_bend.model.entity.ServicoProduto;
import com.blessed.blsd_api_bend.repository.MovimentacaoRepositoryATT;
import com.blessed.blsd_api_bend.repository.ProdutoRepository;
import com.blessed.blsd_api_bend.repository.ServicoProdutoRepository;
import com.blessed.blsd_api_bend.repository.ServicoRepository;
import com.blessed.blsd_api_bend.exception.estoque.EstoqueInsuficienteException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepositoryATT movimentacaoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ServicoProdutoRepository servicoProdutoRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private MovimentacaoService movimentacaoService;

    @Nested
    @DisplayName("Testes de Registro de Movimentação")
    class RegistrarMovimentacaoTest {

        @Test
        @DisplayName("Deve registrar entrada e incrementar estoque com sucesso")
        void registrarEntradaComSucesso() {
            // Arrange
            Produto produto = new Produto();
            produto.setId(1L);
            produto.setQuantidade(new BigDecimal("10.000"));

            MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO();
            dto.setProdutoId(1L);
            dto.setTipo(MovimentacaoATT.TipoMovimentacao.ENTRADA);
            dto.setQuantidade(new BigDecimal("5.000"));

            when(produtoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(produto));
            when(movimentacaoRepository.save(any(MovimentacaoATT.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // Act
            MovimentacaoATT resultado = movimentacaoService.registrar(dto);

            // Assert
            assertEquals(new BigDecimal("15.000"), produto.getQuantidade());
            assertNotNull(resultado);
            verify(produtoRepository, times(1)).save(produto);
            verify(movimentacaoRepository, times(1)).save(any(MovimentacaoATT.class));
        }

        @Test
        @DisplayName("Deve registrar saída e decrementar estoque com sucesso")
        void registrarSaidaComSucesso() {
            Produto produto = new Produto();
            produto.setId(1L);
            produto.setQuantidade(new BigDecimal("20.000"));

            MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO();
            dto.setProdutoId(1L);
            dto.setTipo(MovimentacaoATT.TipoMovimentacao.SAIDA);
            dto.setQuantidade(new BigDecimal("5.000"));

            when(produtoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(produto));
            when(movimentacaoRepository.save(any(MovimentacaoATT.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            movimentacaoService.registrar(dto);

            assertEquals(new BigDecimal("15.000"), produto.getQuantidade());
        }

        @Test
        @DisplayName("Deve lançar exceção ao tentar saída com estoque insuficiente")
        void falharAoSairComEstoqueInsuficiente() {
            Produto produto = new Produto();
            produto.setId(1L);
            produto.setQuantidade(new BigDecimal("2.000"));

            MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO();
            dto.setProdutoId(1L);
            dto.setTipo(MovimentacaoATT.TipoMovimentacao.SAIDA);
            dto.setQuantidade(new BigDecimal("10.000"));

            when(produtoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(produto));

            assertThrows(RuntimeException.class, () -> movimentacaoService.registrar(dto));
            verify(movimentacaoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Testes de Consulta")
    class ConsultaMovimentacaoTest {

        @Test
        @DisplayName("Deve retornar a lista das últimas 10 movimentações")
        void listarUltimasComSucesso() {
            movimentacaoService.listarUltimas();
            verify(movimentacaoRepository, times(1)).findTop10ByOrderByDataHoraDesc();
        }
    }

    @Nested
    @DisplayName("Consumo automático por consulta")
    class ConsumoConsultaTest {

        @Test
        void deveDescontarERegistrarConsumoAssociadoAConsulta() {
            Consulta consulta = new Consulta();
            consulta.setId(44L);
            Servico servico = new Servico();
            servico.setId(3L);
            consulta.setServicos(List.of(servico));

            Produto produto = new Produto();
            produto.setId(8L);
            produto.setNome("Gel");
            produto.setQuantidade(new BigDecimal("2.000"));
            produto.setUnidadeMedida("FRASCO");

            ServicoProduto receita = new ServicoProduto();
            receita.setServico(servico);
            receita.setProduto(produto);
            receita.setQuantidadePorServico(new BigDecimal("0.125"));

            when(servicoRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(servico));
            when(servicoProdutoRepository.findByServicoIdIn(List.of(3L))).thenReturn(List.of(receita));
            when(produtoRepository.findByIdInForUpdate(List.of(8L))).thenReturn(List.of(produto));
            when(movimentacaoRepository.existsByConsulta_IdAndProduto_Id(44L, 8L)).thenReturn(false);
            when(movimentacaoRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

            movimentacaoService.consumirPorConsulta(consulta);

            assertEquals(new BigDecimal("1.875"), produto.getQuantidade());
            verify(movimentacaoRepository).saveAll(argThat(movimentacoes -> {
                MovimentacaoATT movimentacao = movimentacoes.iterator().next();
                return movimentacao.getConsulta() == consulta
                        && movimentacao.getProduto() == produto
                        && movimentacao.getQuantidade().compareTo(new BigDecimal("0.125")) == 0;
            }));
        }

        @Test
        void deveBloquearConsumoQuandoEstoqueForInsuficiente() {
            Consulta consulta = new Consulta();
            consulta.setId(45L);
            Servico servico = new Servico();
            servico.setId(4L);
            consulta.setServicos(List.of(servico));

            Produto produto = new Produto();
            produto.setId(9L);
            produto.setNome("Máscara");
            produto.setQuantidade(new BigDecimal("0.100"));
            produto.setUnidadeMedida("FRASCO");

            ServicoProduto receita = new ServicoProduto();
            receita.setServico(servico);
            receita.setProduto(produto);
            receita.setQuantidadePorServico(new BigDecimal("0.250"));

            when(servicoRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(servico));
            when(servicoProdutoRepository.findByServicoIdIn(List.of(4L))).thenReturn(List.of(receita));
            when(produtoRepository.findByIdInForUpdate(List.of(9L))).thenReturn(List.of(produto));
            when(movimentacaoRepository.existsByConsulta_IdAndProduto_Id(45L, 9L)).thenReturn(false);

            assertThrows(EstoqueInsuficienteException.class,
                    () -> movimentacaoService.consumirPorConsulta(consulta));
            verify(movimentacaoRepository, never()).saveAll(anyList());
            verify(produtoRepository, never()).saveAll(anyList());
        }
    }
}