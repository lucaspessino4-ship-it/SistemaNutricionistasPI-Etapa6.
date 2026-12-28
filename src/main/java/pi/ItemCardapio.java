package pi;
import java.math.BigDecimal;
public record ItemCardapio(Alimento alimento,BigDecimal perCapita){public ItemCardapio{if(alimento==null||perCapita==null||perCapita.signum()<=0)throw new IllegalArgumentException("Porção inválida");}}