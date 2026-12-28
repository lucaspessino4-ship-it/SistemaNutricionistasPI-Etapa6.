package pi;

import java.math.BigDecimal;

public record ItemCardapio(Alimento alimento, BigDecimal perCapita) {
    public ItemCardapio {
        if (alimento == null) throw new IllegalArgumentException("Escolha o alimento.");
        if (perCapita == null || perCapita.signum() <= 0) {
            throw new IllegalArgumentException("A porção por pessoa deve ser positiva.");
        }
        // A coluna DECIMAL(10,3) permite até sete dígitos na parte inteira.
        if (perCapita.stripTrailingZeros().scale() > 3
                || perCapita.compareTo(new BigDecimal("9999999.999")) > 0) {
            throw new IllegalArgumentException("Use até sete dígitos inteiros e três casas decimais.");
        }
        perCapita = perCapita.setScale(3);
    }
}
