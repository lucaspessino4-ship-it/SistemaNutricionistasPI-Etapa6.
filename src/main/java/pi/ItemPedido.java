package pi;
import java.math.BigDecimal;
public record ItemPedido(Alimento alimento,BigDecimal perCapita,BigDecimal total){}