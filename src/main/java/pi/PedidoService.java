package pi;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class PedidoService {
    private final ConsultaCardapios menus;
    private final PedidoRepository repositorio;
    private final Clock relogio;

    public PedidoService(ConsultaCardapios menus, PedidoRepository repositorio,
                         Clock relogio) {
        this.menus = menus;
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public List<ItemPedido> simular(int cardapioId, int pessoas) {
        return Calculadora.calcular(menus.buscarCardapio(cardapioId), pessoas);
    }

    public Pedido gerar(int cardapioId, int pessoas) {
        Cardapio menu = menus.buscarCardapio(cardapioId);
        var pedido = new Pedido(UUID.randomUUID(), menu, pessoas, LocalDate.now(relogio));
        repositorio.salvar(pedido);
        return pedido;
    }

    public List<Pedido> consultar() {
        return repositorio.listar();
    }
}
