package pi;
import java.math.BigDecimal;
public final class Calculadora {public BigDecimal total(BigDecimal porcao,int pessoas){if(porcao==null||porcao.signum()<=0||pessoas<=0)throw new IllegalArgumentException("Quantidade inválida");return porcao.multiply(BigDecimal.valueOf(pessoas));}}