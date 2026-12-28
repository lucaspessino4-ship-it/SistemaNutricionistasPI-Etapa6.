package pi.testes;

import pi.Alimento;
import pi.Cardapio;
import pi.ItemCardapio;
import pi.Pedido;
import pi.jdbc.Banco;
import pi.jdbc.JdbcPedidoRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class TesteTransacao {
    private final Banco banco;

    public TesteTransacao(Banco banco) {
        this.banco = banco;
    }

    public void exigirBaseVazia() {
        banco.consultar(c -> {
            if (!"nutricionistas_etapa6_testes".equals(c.getCatalog())) {
                throw new IllegalStateException("Use somente a base nutricionistas_etapa6_testes.");
            }
            try (var st = c.createStatement(); var rs = st.executeQuery("""
                    SELECT (SELECT COUNT(*) FROM pedidos) + (SELECT COUNT(*) FROM cardapios)
                         + (SELECT COUNT(*) FROM alimentos)
                    """)) {
                rs.next();
                if (rs.getInt(1) != 0) throw new IllegalStateException("A base de testes precisa estar vazia.");
            }
            var meta = c.getMetaData();
            System.out.println("MySQL " + meta.getDatabaseProductVersion() + " / " + meta.getDriverName()
                    + " " + meta.getDriverMajorVersion() + "." + meta.getDriverMinorVersion());
            return null;
        });
    }

    public void verificarRollback() {
        var repo = new JdbcPedidoRepository(banco);
        var menu = repo.listar().get(0).cardapio();
        // Simula a falha diretamente no adaptador, depois de uma primeira linha válida.
        var ausente = new Alimento(9999, "Inexistente", "Teste", "kg");
        var itens = List.of(menu.itens().get(0), new ItemCardapio(ausente, BigDecimal.ONE));
        var invalido = new Cardapio(menu.id(), menu.nome(), menu.descricao(), itens);
        var antes = contar();
        try {
            repo.salvar(new Pedido(UUID.randomUUID(), invalido, 1, LocalDate.now()));
            throw new AssertionError("O MySQL aceitou um alimento inexistente.");
        } catch (IllegalStateException e) {
            if (!(e.getCause() instanceof SQLException sql) || sql.getErrorCode() != 1452) throw e;
        }
        var depois = contar();
        if (!antes.equals(depois)) throw new AssertionError("O pedido foi gravado parcialmente.");
        System.out.println("[OK] Reversão após erro 1452 de chave estrangeira.");
        System.out.println("Contagem de pedidos e itens antes " + antes + " e depois " + depois);
    }

    private List<Integer> contar() {
        return banco.consultar(c -> {
            try (var st = c.createStatement(); var rs = st.executeQuery(
                    "SELECT (SELECT COUNT(*) FROM pedidos), (SELECT COUNT(*) FROM itens_pedido)")) {
                rs.next();
                return List.of(rs.getInt(1), rs.getInt(2));
            }
        });
    }
}
