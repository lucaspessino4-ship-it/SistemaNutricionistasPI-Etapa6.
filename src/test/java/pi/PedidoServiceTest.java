package pi;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PedidoServiceTest {
    private PedidoService pedidos;

    @BeforeEach
    void prepararCenario() {
        var catalogo = new CatalogoMemoria();
        Exemplo.carregar(new CadastroService(catalogo));
        // No horário de São Paulo ainda é dia 28.
        Clock relogio = Clock.fixed(Instant.parse("2026-12-29T01:00:00Z"),
                ZoneId.of("America/Sao_Paulo"));
        pedidos = new PedidoService(catalogo, new MemoriaPedidoRepository(), relogio);
    }

    @Test
    void simulacaoNaoIncluiPedidoNoHistorico() {
        var itens = pedidos.simular(1, 100);
        assertEquals(List.of("Arroz", "Feijão", "Frango"),
                itens.stream().map(i -> i.alimento().nome()).toList());
        assertEquals(List.of(new BigDecimal("8.000"), new BigDecimal("6.000"),
                new BigDecimal("12.000")), itens.stream().map(ItemPedido::total).toList());
        assertTrue(pedidos.consultar().isEmpty());
    }

    @Test
    void salvaUmaVezComDataLocalEItensDaPrevia() {
        var previa = pedidos.simular(1, 100);
        Pedido salvo = pedidos.gerar(1, 100);

        assertEquals(List.of(salvo), pedidos.consultar());
        assertEquals(LocalDate.of(2026, 12, 28), salvo.data());
        assertEquals(100, salvo.pessoas());
        assertEquals(previa, salvo.itens());
    }

    @Test
    void historicoPreservaOrdemEIdentificadoresDistintos() {
        Pedido primeiro = pedidos.gerar(1, 100);
        Pedido segundo = pedidos.gerar(1, 25);
        assertNotEquals(primeiro.id(), segundo.id());
        assertEquals(List.of(primeiro, segundo), pedidos.consultar());
        assertEquals(new BigDecimal("8.000"), primeiro.itens().get(0).total());
        assertEquals(new BigDecimal("2.000"), segundo.itens().get(0).total());
    }

    @Test
    void rejeitaCardapioDesconhecidoSemGravar() {
        assertThrows(IllegalArgumentException.class, () -> pedidos.gerar(99, 100));
        assertTrue(pedidos.consultar().isEmpty());
    }

    @Test
    void publicoInvalidoMantemHistoricoAnterior() {
        Pedido valido = pedidos.gerar(1, 100);
        assertThrows(IllegalArgumentException.class, () -> pedidos.gerar(1, 0));
        assertEquals(List.of(valido), pedidos.consultar());
    }
}
