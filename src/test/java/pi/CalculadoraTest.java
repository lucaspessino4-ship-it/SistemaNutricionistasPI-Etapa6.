package pi;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class CalculadoraTest {
    @Test
    void calculaOitoQuilosDeArrozParaCemPessoas() {
        BigDecimal total = Calculadora.total(new BigDecimal("0.080"), 100);

        // A comparação numérica aceita 8 e 8.000 como o mesmo valor.
        assertEquals(0, new BigDecimal("8").compareTo(total),
                () -> "Esperado 8 kg, obtido " + total);
    }

    @ParameterizedTest(name = "{0} por pessoa × {1} pessoas = {2}")
    @CsvSource({
        "0.001, 1, 0.001",
        "0.060, 100, 6",
        "0.120, 100, 12",
        "0.125, 37, 4.625",
        "0.333, 3, 0.999"
    })
    void multiplicaSemArredondar(BigDecimal porcao, int pessoas, BigDecimal esperado) {
        BigDecimal total = Calculadora.total(porcao, pessoas);
        assertEquals(0, esperado.compareTo(total), () -> "Total obtido = " + total);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejeitaPublicoInvalido(int pessoas) {
        assertThrows(IllegalArgumentException.class,
                () -> Calculadora.total(BigDecimal.ONE, pessoas));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-0.001"})
    void rejeitaPorcaoAusenteOuNaoPositiva(BigDecimal porcao) {
        assertThrows(IllegalArgumentException.class, () -> Calculadora.total(porcao, 10));
    }

    @Test
    void calculaOsItensSeparadamenteMantendoAlimentoEUnidade() {
        var arroz = new Alimento(1, "Arroz", "Grãos", "kg");
        var suco = new Alimento(2, "Suco", "Bebida", "L");
        var menu = new Cardapio(1, "Almoço", "", List.of(
                new ItemCardapio(arroz, new BigDecimal("0.080")),
                new ItemCardapio(suco, new BigDecimal("0.200"))));

        List<ItemPedido> itens = Calculadora.calcular(menu, 25);

        assertEquals(2, itens.size());
        assertAll(
                () -> assertEquals(arroz, itens.get(0).alimento()),
                () -> assertEquals(0, new BigDecimal("2").compareTo(itens.get(0).total())),
                () -> assertEquals(suco, itens.get(1).alimento()),
                () -> assertEquals(0, new BigDecimal("5").compareTo(itens.get(1).total())));
    }
}
