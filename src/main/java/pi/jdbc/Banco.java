package pi.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Toda operação de escrita usa uma única conexão até o commit ou rollback. */
public final class Banco {
    @FunctionalInterface
    public interface Operacao<T> {
        T aplicar(Connection c) throws SQLException;
    }

    private final String url;
    private final String usuario;
    private final String senha;

    public Banco() {
        url = variavel("PI_DB_URL");
        usuario = variavel("PI_DB_USUARIO");
        senha = variavel("PI_DB_SENHA");
        if (!url.startsWith("jdbc:mysql://")) throw new IllegalStateException("Use uma URL JDBC MySQL.");
    }

    private static String variavel(String nome) {
        var valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) throw new IllegalStateException("Defina " + nome + ".");
        return valor;
    }

    public <T> T consultar(Operacao<T> operacao) {
        try (var c = DriverManager.getConnection(url, usuario, senha)) {
            return operacao.aplicar(c);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("O código informado já está em uso.", e);
            }
            throw new IllegalStateException("Falha no MySQL. Confira a conexão e a estrutura da base.", e);
        }
    }

    void transacao(Operacao<Void> operacao) {
        consultar(c -> {
            c.setAutoCommit(false);
            try {
                operacao.aplicar(c);
                c.commit();
                return null;
            } catch (SQLException | RuntimeException erro) {
                try {
                    c.rollback();
                } catch (SQLException falha) {
                    erro.addSuppressed(falha);
                }
                throw erro;
            }
        });
    }
}
