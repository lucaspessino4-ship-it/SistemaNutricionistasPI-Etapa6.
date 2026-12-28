package pi;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import pi.desktop.Janela;
import pi.jdbc.Banco;
import pi.jdbc.CatalogoJdbc;
import pi.jdbc.JdbcPedidoRepository;
import pi.testes.TestesSistema;
import pi.testes.TesteTransacao;

/** Monta os serviços conforme o modo de execução. Sem argumentos, executa a suíte em memória. */
public final class Principal {
    private Principal() {}

    public static void main(String[] args) {
        String modo = args.length == 0 ? "--testar" : args[0];
        boolean teste = switch (modo) {
            case "--testar", "--testar-mysql" -> true;
            case "--desktop", "--mysql" -> false;
            default -> throw new IllegalArgumentException("Use --testar, --testar-mysql, --desktop ou --mysql.");
        };
        boolean mysql = modo.equals("--mysql") || modo.equals("--testar-mysql");
        Banco banco = mysql ? new Banco() : null;
        Catalogo catalogo = mysql ? new CatalogoJdbc(banco) : new CatalogoMemoria();
        PedidoRepository repo = mysql ? new JdbcPedidoRepository(banco) : new MemoriaPedidoRepository();
        Clock relogio = teste ? Clock.fixed(Instant.parse("2026-12-28T12:00:00Z"), ZoneOffset.UTC)
                              : Clock.systemDefaultZone();
        var cadastro = new CadastroService(catalogo);
        var pedidos = new PedidoService(catalogo, repo, relogio);
        if (teste) {
            testar(cadastro, pedidos, banco);
        } else {
            if (!mysql) Exemplo.carregar(cadastro);
            Janela.abrir(cadastro, pedidos, mysql);
        }
    }

    private static void testar(CadastroService cadastro, PedidoService pedidos, Banco banco) {
        var jdbc = banco == null ? null : new TesteTransacao(banco);
        if (jdbc != null) jdbc.exigirBaseVazia();
        else System.out.println("Sistema Nutricionistas PI / Etapa 6 / Memória");
        int total = new TestesSistema(cadastro, pedidos).executar();
        if (jdbc != null) {
            jdbc.verificarRollback();
            total++;
        }
        System.out.printf("Resultado final: %d testes aprovados, 0 falhas.%n", total);
    }
}
