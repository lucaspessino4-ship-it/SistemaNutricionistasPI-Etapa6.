package pi.jdbc;

import pi.Alimento;
import pi.Cardapio;
import pi.Catalogo;
import pi.ItemCardapio;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class CatalogoJdbc implements Catalogo {
    private final Banco banco;

    public CatalogoJdbc(Banco banco) {
        this.banco = banco;
    }

    @Override
    public void incluir(Alimento a) {
        banco.transacao(c -> {
            var sql = "INSERT INTO alimentos(id,nome,categoria,unidade) VALUES (?,?,?,?)";
            try (var st = c.prepareStatement(sql)) {
                st.setInt(1, a.id());
                st.setString(2, a.nome());
                st.setString(3, a.categoria());
                st.setString(4, a.unidade());
                st.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void incluir(Cardapio menu) {
        banco.transacao(c -> {
            try (var st = c.prepareStatement("INSERT INTO cardapios(id,nome,descricao) VALUES (?,?,?)")) {
                st.setInt(1, menu.id());
                st.setString(2, menu.nome());
                st.setString(3, menu.descricao());
                st.executeUpdate();
            }
            var sql = "INSERT INTO itens_cardapio(cardapio_id,alimento_id,per_capita) VALUES (?,?,?)";
            try (var st = c.prepareStatement(sql)) {
                for (var i : menu.itens()) {
                    st.setInt(1, menu.id());
                    st.setInt(2, i.alimento().id());
                    st.setBigDecimal(3, i.perCapita());
                    st.addBatch();
                }
                st.executeBatch();
            }
            return null;
        });
    }

    @Override
    public List<Alimento> alimentos() {
        return banco.consultar(c -> {
            var lista = new ArrayList<Alimento>();
            var sql = "SELECT id AS alimento_id,nome AS alimento,categoria,unidade FROM alimentos ORDER BY id";
            try (var st = c.prepareStatement(sql); var rs = st.executeQuery()) {
                while (rs.next()) lista.add(lerAlimento(rs));
            }
            return List.copyOf(lista);
        });
    }

    static Alimento lerAlimento(ResultSet rs) throws SQLException {
        return new Alimento(rs.getInt("alimento_id"), rs.getString("alimento"),
                rs.getString("categoria"), rs.getString("unidade"));
    }

    @Override
    public List<Cardapio> cardapios() {
        return selecionar(null);
    }

    @Override
    public Cardapio buscarCardapio(int id) {
        return selecionar(id).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cardápio não encontrado."));
    }

    private List<Cardapio> selecionar(Integer filtro) {
        var sql = """
                SELECT m.id, m.nome, m.descricao, i.per_capita, i.alimento_id,
                       a.nome AS alimento, a.categoria, a.unidade
                  FROM cardapios m JOIN itens_cardapio i ON i.cardapio_id = m.id
                  JOIN alimentos a ON a.id = i.alimento_id
                """ + (filtro == null ? "" : " WHERE m.id = ?") + " ORDER BY m.id, i.seq";
        return banco.consultar(c -> {
            var resultado = new ArrayList<Cardapio>();
            try (var st = c.prepareStatement(sql)) {
                if (filtro != null) st.setInt(1, filtro);
                try (var rs = st.executeQuery()) {
                    boolean linha = rs.next();
                    while (linha) {
                        var itens = new ArrayList<ItemCardapio>();
                        int id = rs.getInt("id");
                        String nome = rs.getString("nome");
                        String descricao = rs.getString("descricao");
                        do {
                            itens.add(new ItemCardapio(lerAlimento(rs), rs.getBigDecimal("per_capita")));
                            linha = rs.next();
                        } while (linha && rs.getInt("id") == id);
                        resultado.add(new Cardapio(id, nome, descricao, itens));
                    }
                }
            }
            return List.copyOf(resultado);
        });
    }
}
