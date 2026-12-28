package pi;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CadastroServiceTest {
    private final CadastroService cadastro = new CadastroService(new CatalogoMemoria());

    @Test
    void consultaAlimentoSemEspacosNasExtremidades() {
        cadastro.cadastrarAlimento(4, "  Suco  ", "Bebida", "L");
        assertEquals(List.of(new Alimento(4, "Suco", "Bebida", "L")), cadastro.alimentos());
    }

    @Test
    void rejeitaNomeEmBrancoSemIncluirRegistro() {
        assertThrows(IllegalArgumentException.class,
                () -> cadastro.cadastrarAlimento(4, "  ", "Bebida", "L"));
        assertTrue(cadastro.alimentos().isEmpty());
    }

    @Test
    void codigoRepetidoNaoSubstituiAlimentoAnterior() {
        cadastro.cadastrarAlimento(4, "Suco", "Bebida", "L");
        assertThrows(IllegalArgumentException.class,
                () -> cadastro.cadastrarAlimento(4, "Leite", "Bebida", "L"));
        assertEquals(List.of(new Alimento(4, "Suco", "Bebida", "L")), cadastro.alimentos());
    }

    @Test
    void vinculaPorcaoAoAlimentoCadastrado() {
        cadastro.cadastrarAlimento(4, "Suco", "Bebida", "L");
        var porcao = new CadastroService.Porcao(4, new BigDecimal("0.200"));
        cadastro.cadastrarCardapio(2, "Lanche", "", List.of(porcao));

        var esperado = new ItemCardapio(new Alimento(4, "Suco", "Bebida", "L"),
                new BigDecimal("0.200"));
        assertEquals(List.of(new Cardapio(2, "Lanche", "", List.of(esperado))),
                cadastro.cardapios());
    }

    @Test
    void alimentoInexistenteImpedeSalvarCardapioParcial() {
        cadastro.cadastrarAlimento(4, "Suco", "Bebida", "L");
        var itens = List.of(new CadastroService.Porcao(4, BigDecimal.ONE),
                new CadastroService.Porcao(99, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> cadastro.cadastrarCardapio(2, "Lanche", "", itens));
        assertTrue(cadastro.cardapios().isEmpty());
    }
}
