package pi.jdbc;

import pi.Calculadora;
import pi.Cardapio;
import pi.ItemCardapio;
import pi.Pedido;
import pi.PedidoRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class JdbcPedidoRepository implements PedidoRepository {
    private final Banco banco;

    public JdbcPedidoRepository(Banco banco) {
        this.banco = banco;
    }

    @Override
    public void salvar(Pedido pedido) {
        banco.transacao(c -> {
            inserirCabecalho(c, pedido);
            inserirItens(c, pedido);
            return null;
        });
    }

    private void inserirCabecalho(Connection c, Pedido p) throws SQLException {
        var sql = "INSERT INTO pedidos(id,cardapio_id,pessoas,data_pedido) VALUES (?,?,?,?)";
        try (var st = c.prepareStatement(sql)) {
            st.setString(1, p.id().toString());
            st.setInt(2, p.cardapio().id());
            st.setInt(3, p.pessoas());
            st.setDate(4, Date.valueOf(p.data()));
            st.executeUpdate();
        }
    }

    private void inserirItens(Connection c, Pedido p) throws SQLException {
        var sql = "INSERT INTO itens_pedido(pedido_id,alimento_id,per_capita,total) VALUES (?,?,?,?)";
        try (var st = c.prepareStatement(sql)) {
            for (var item : p.itens()) {
                st.setString(1, p.id().toString());
                st.setInt(2, item.alimento().id());
                st.setBigDecimal(3, item.porcao().perCapita());
                st.setBigDecimal(4, item.total());
                st.addBatch();
            }
            st.executeBatch();
        }
    }

    @Override
    public List<Pedido> listar() {
        var sql = """
                SELECT p.id, p.data_pedido, p.cardapio_id, p.pessoas, m.nome, m.descricao,
                       i.alimento_id, i.per_capita, i.total, a.nome AS alimento, a.categoria, a.unidade
                  FROM pedidos p JOIN cardapios m ON m.id = p.cardapio_id
                  JOIN itens_pedido i ON i.pedido_id = p.id
                  JOIN alimentos a ON a.id = i.alimento_id
                 ORDER BY p.seq, i.seq
                """;
        return banco.consultar(c -> {
            try (var st = c.prepareStatement(sql); var rs = st.executeQuery()) {
                return agruparPedidos(rs);
            }
        });
    }

    private List<Pedido> agruparPedidos(ResultSet rs) throws SQLException {
        var pedidos = new ArrayList<Pedido>();
        boolean linha = rs.next();
        while (linha) {
            String id = rs.getString("id");
            int pessoas = rs.getInt("pessoas");
            int menuId = rs.getInt("cardapio_id");
            String nome = rs.getString("nome");
            String descricao = rs.getString("descricao");
            var data = rs.getDate("data_pedido").toLocalDate();
            var itens = new ArrayList<ItemCardapio>();
            do {
                var porcao = rs.getBigDecimal("per_capita");
                if (Calculadora.total(porcao, pessoas).compareTo(rs.getBigDecimal("total")) != 0) {
                    throw new SQLException("Total inconsistente no pedido " + id);
                }
                itens.add(new ItemCardapio(CatalogoJdbc.lerAlimento(rs), porcao));
                linha = rs.next();
            } while (linha && id.equals(rs.getString("id")));
            var menu = new Cardapio(menuId, nome, descricao, itens);
            pedidos.add(new Pedido(UUID.fromString(id), menu, pessoas, data));
        }
        return List.copyOf(pedidos);
    }
}
