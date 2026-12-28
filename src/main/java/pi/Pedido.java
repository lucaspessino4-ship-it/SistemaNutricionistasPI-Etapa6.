package pi;
import java.util.*;
public record Pedido(UUID id,Cardapio cardapio,int pessoas,List<ItemPedido> itens){public Pedido{itens=List.copyOf(itens);}}