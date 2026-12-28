package pi;

import java.math.BigDecimal;

public record ItemPedido(ItemCardapio porcao, BigDecimal total) {
    public ItemPedido {
        if (porcao == null || total == null || total.signum() <= 0) {
            throw new IllegalArgumentException("Item do pedido inválido.");
        }
    }

    public Alimento alimento() {
        return porcao.alimento();
    }
}
