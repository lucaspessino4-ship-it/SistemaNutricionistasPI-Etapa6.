package pi;

import java.math.BigDecimal;
import java.util.List;
import pi.CadastroService.Porcao;

/** Valores do almoço escolar descrito no documento do projeto desktop. */
public final class Exemplo {
    private Exemplo() {}

    public static void carregar(CadastroService cadastro) {
        cadastro.cadastrarAlimento(1, "Arroz", "Grãos", "kg");
        cadastro.cadastrarAlimento(2, "Feijão", "Grãos", "kg");
        cadastro.cadastrarAlimento(3, "Frango", "Proteína", "kg");
        cadastro.cadastrarCardapio(1, "Almoço Escolar", "Arroz, feijão e frango", List.of(
                new Porcao(1, new BigDecimal("0.080")),
                new Porcao(2, new BigDecimal("0.060")),
                new Porcao(3, new BigDecimal("0.120"))));
    }
}
