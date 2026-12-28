package pi;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import pi.jdbc.Banco;
import pi.jdbc.CatalogoJdbc;
import pi.jdbc.JdbcPedidoRepository;
import pi.testes.TestesSistema;
import pi.testes.TesteTransacao;

public final class Principal {
    private Principal() {}

    public static void main(String[] args) {
        String modo = args.length == 0 ? "--testar" : args[0];
        switch (modo) {
            case "--testar" -> testar(null);
            case "--testar-mysql" -> testar(new Banco());
            default -> throw new IllegalArgumentException("Modo desconhecido.");
        }
    }

    private static void testar(Banco banco) {
        var relogio = Clock.fixed(Instant.parse("2026-12-28T12:00:00Z"), ZoneOffset.UTC);
        Catalogo catalogo = banco == null ? new CatalogoMemoria() : new CatalogoJdbc(banco);
        PedidoRepository repo = banco == null ? new MemoriaPedidoRepository() : new JdbcPedidoRepository(banco);
        var jdbc = banco == null ? null : new TesteTransacao(banco);
        if (jdbc != null) jdbc.exigirBaseVazia();
        else System.out.println("Sistema Nutricionistas PI / Etapa 6 / Memória");
        var testes = new TestesSistema(new CadastroService(catalogo), new PedidoService(catalogo, repo, relogio));
        int total = testes.executar();
        if (jdbc != null) {
            jdbc.verificarRollback();
            total++;
        }
        System.out.printf("Resultado final: %d testes aprovados, 0 falhas.%n", total);
    }
}
