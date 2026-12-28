package pi;

import java.math.BigDecimal;
import java.util.List;

/** Regra de consumo comum à prévia, ao pedido e à conferência de dados persistidos. */
public final class Calculadora {
    private Calculadora() {}

    public static BigDecimal total(BigDecimal porcao, int pessoas) {
        Campos.positivo(pessoas, "Número de pessoas");
        if (porcao == null || porcao.signum() <= 0) {
            throw new IllegalArgumentException("Informe uma porção positiva.");
        }
        return porcao.multiply(BigDecimal.valueOf(pessoas));
    }

    public static List<ItemPedido> calcular(Cardapio menu, int pessoas) {
        return menu.itens().stream()
                .map(i -> new ItemPedido(i, total(i.perCapita(), pessoas)))
                .toList();
    }
}
