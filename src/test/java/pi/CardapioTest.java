package pi;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class CardapioTest {
    private final Alimento arroz = new Alimento(1, "Arroz", "Grãos", "kg");
    private final ItemCardapio item = new ItemCardapio(arroz, new BigDecimal("0.080"));

    @Test
    void exigePeloMenosUmAlimento() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cardapio(1, "Almoço", "", List.of()));
    }

    @Test
    void impedeRepetirAlimentoMesmoComOutraPorcao() {
        var repetido = new ItemCardapio(arroz, new BigDecimal("0.100"));
        assertThrows(IllegalArgumentException.class,
                () -> new Cardapio(1, "Almoço", "", List.of(item, repetido)));
    }

    @Test
    void preservaOsItensAoLimparORascunho() {
        var rascunho = new ArrayList<>(List.of(item));
        var menu = new Cardapio(1, "Almoço", "", rascunho);
        rascunho.clear();
        assertEquals(List.of(item), menu.itens());
        assertThrows(UnsupportedOperationException.class, () -> menu.itens().clear());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.001", "0.0800", "9999999.999"})
    void aceitaLimitesEIgnoraZerosFinais(BigDecimal valor) {
        var porcao = new ItemCardapio(arroz, valor);
        assertEquals(0, valor.compareTo(porcao.perCapita()));
        assertEquals(3, porcao.perCapita().scale());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.0001", "10000000"})
    void rejeitaPerdaDePrecisaoOuExcessoDeDigitos(BigDecimal valor) {
        assertThrows(IllegalArgumentException.class, () -> new ItemCardapio(arroz, valor));
    }
}
