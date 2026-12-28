package pi;
import java.util.*;
public final class MemoriaPedidoRepository implements PedidoRepository{private final Map<UUID,Pedido> dados=new LinkedHashMap<>();public void salvar(Pedido p){dados.put(p.id(),p);}public List<Pedido> listar(){return List.copyOf(dados.values());}}