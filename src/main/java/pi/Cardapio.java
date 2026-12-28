package pi;
import java.util.*;
public record Cardapio(int id,String nome,List<ItemCardapio> itens){public Cardapio{if(id<=0||nome==null||nome.isBlank()||itens==null||itens.isEmpty())throw new IllegalArgumentException("Cardápio inválido");itens=List.copyOf(itens);if(itens.stream().map(i->i.alimento().id()).distinct().count()!=itens.size())throw new IllegalArgumentException("Alimento repetido");}}