package pi;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MemoriaPedidoRepository implements PedidoRepository {
    private final Map<UUID, Pedido> dados = new LinkedHashMap<>();

    @Override
    public synchronized void salvar(Pedido p) {
        if (dados.putIfAbsent(p.id(), p) != null) {
            throw new IllegalArgumentException("Pedido já registrado.");
        }
    }

    @Override
    public synchronized List<Pedido> listar() {
        return List.copyOf(dados.values());
    }
}
