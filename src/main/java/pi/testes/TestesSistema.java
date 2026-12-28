package pi.testes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import pi.CadastroService;
import pi.CadastroService.Porcao;
import pi.Exemplo;
import pi.PedidoService;

/** A mesma suíte é executada para os dois tipos de armazenamento. */
public final class TestesSistema {
    private final CadastroService cadastro;
    private final PedidoService pedidos;
    private int total;

    public TestesSistema(CadastroService cadastro, PedidoService pedidos) {
        this.cadastro = cadastro;
        this.pedidos = pedidos;
    }

    public int executar() {
        Exemplo.carregar(cadastro);
        verificarAlmoco();
        verificarEntradasInvalidas();
        verificarHistorico();
        return total;
    }

    private void verificarAlmoco() {
        igual("Alimentos cadastrados", 3, cadastro.alimentos().size());
        igual("Nome e acentuação", "Feijão", cadastro.alimentos().get(1).nome());
        igual("Cardápio com três porções", 3, cadastro.cardapios().get(0).itens().size());
        var previa = pedidos.simular(1, 100);
        igual("Simulação sem gravar", 0, pedidos.consultar().size());
        igual("Uma linha por alimento", 3, previa.size());
        String[] totais = {"8.000", "6.000", "12.000"};
        for (int i = 0; i < totais.length; i++) {
            var linha = previa.get(i);
            igual(linha.alimento().nome() + " para 100 pessoas", new BigDecimal(totais[i]), linha.total());
            System.out.printf("     %s x 100 = %s %s%n", linha.porcao().perCapita(),
                    linha.total(), linha.alimento().unidade());
        }
        var p = pedidos.gerar(1, 100);
        igual("Prévia e pedido iguais", previa, p.itens());
        igual("Data do relógio de teste", LocalDate.of(2026, 12, 28), p.data());
        igual("Releitura do pedido completo", List.of(p), pedidos.consultar());
    }

    private void verificarEntradasInvalidas() {
        rejeita("Nome em branco", () -> cadastro.cadastrarAlimento(4, " ", "Grãos", "kg"));
        rejeita("Categoria ausente", () -> cadastro.cadastrarAlimento(4, "Aveia", null, "kg"));
        rejeita("Unidade ausente", () -> cadastro.cadastrarAlimento(4, "Aveia", "Grãos", ""));
        rejeita("Código inválido", () -> cadastro.cadastrarAlimento(0, "Aveia", "Grãos", "kg"));
        rejeita("Código repetido", () -> cadastro.cadastrarAlimento(1, "Aveia", "Grãos", "kg"));
        var arroz = new Porcao(1, new BigDecimal("0.08"));
        rejeita("Nome do cardápio vazio", () -> cadastro.cadastrarCardapio(2, "", "", List.of(arroz)));
        rejeita("Cardápio vazio", () -> cadastro.cadastrarCardapio(2, "A", "", List.of()));
        rejeita("Cardápio repetido", () -> cadastro.cadastrarCardapio(1, "B", "", List.of(arroz)));
        rejeita("Alimento repetido", () -> cadastro.cadastrarCardapio(2, "C", "", List.of(arroz, arroz)));
        rejeita("Alimento inexistente", () -> tentarPorcao(55, "1"));
        rejeita("Porção zero", () -> tentarPorcao(1, "0"));
        rejeita("Porção negativa", () -> tentarPorcao(1, "-1"));
        rejeita("Quarta casa decimal", () -> tentarPorcao(1, "0.0001"));
        rejeita("Porção acima do limite", () -> tentarPorcao(1, "10000000"));
        rejeita("Zero pessoas", () -> pedidos.gerar(1, 0));
        rejeita("Público negativo", () -> pedidos.gerar(1, -2));
        rejeita("Cardápio inexistente", () -> pedidos.gerar(7, 100));
        igual("Sem registros inválidos", List.of(3, 1, 1),
                List.of(cadastro.alimentos().size(), cadastro.cardapios().size(), pedidos.consultar().size()));
    }

    private void tentarPorcao(int id, String valor) {
        cadastro.cadastrarCardapio(2, "Teste", "", List.of(new Porcao(id, new BigDecimal(valor))));
    }

    private void verificarHistorico() {
        cadastro.cadastrarAlimento(4, "  Suco  ", "Bebida", "L");
        igual("Remoção de espaços", "Suco", cadastro.alimentos().get(3).nome());
        var porcoes = new ArrayList<Porcao>();
        porcoes.add(new Porcao(4, new BigDecimal("0.125")));
        cadastro.cadastrarCardapio(2, "Lanche", "", porcoes);
        porcoes.clear();
        igual("Lista de porções independente", 1, cadastro.cardapios().get(1).itens().size());
        var lanche = pedidos.gerar(2, 3);
        var historico = pedidos.consultar();
        igual("Ordem de inclusão", lanche, historico.get(1));
        var item = historico.get(1).itens().get(0);
        igual("0,125 litro para três pessoas", new BigDecimal("0.375"), item.total());
        igual("Unidade preservada", "L", item.alimento().unidade());
        igual("Primeiro pedido preservado", 3, historico.get(0).itens().size());
    }

    private void igual(String nome, Object esperado, Object obtido) {
        if (!Objects.equals(esperado, obtido)) {
            throw new AssertionError(nome + " | esperado " + esperado + " | obtido " + obtido);
        }
        passou(nome);
    }

    private void rejeita(String nome, Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException esperada) {
            passou(nome);
            return;
        }
        throw new AssertionError("Valor inválido aceito em " + nome);
    }

    private void passou(String nome) {
        System.out.printf("[OK] %02d  %s%n", ++total, nome);
    }
}
