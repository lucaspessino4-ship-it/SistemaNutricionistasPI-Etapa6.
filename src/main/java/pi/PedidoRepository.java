package pi;

import java.util.List;

/** Grava pedidos completos e devolve o histórico em ordem de inclusão. */
public interface PedidoRepository {
    void salvar(Pedido pedido);
    List<Pedido> listar();
}
