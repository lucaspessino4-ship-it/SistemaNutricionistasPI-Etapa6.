package pi;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** O cardápio imutável contém as porções que valiam na data do pedido. */
public record Pedido(UUID id, Cardapio cardapio, int pessoas, LocalDate data) {
    public Pedido {
        Objects.requireNonNull(id);
        Objects.requireNonNull(data);
        Objects.requireNonNull(cardapio);
        Campos.positivo(pessoas, "Número de pessoas");
    }

    public List<ItemPedido> itens() {
        return Calculadora.calcular(cardapio, pessoas);
    }
}
