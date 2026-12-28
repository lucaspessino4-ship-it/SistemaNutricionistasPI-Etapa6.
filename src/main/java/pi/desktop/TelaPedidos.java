package pi.desktop;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import pi.CadastroService;
import pi.Cardapio;
import pi.PedidoService;

final class TelaPedidos extends Tela {
    private final CadastroService cadastro;
    private final PedidoService pedidos;
    private final JComboBox<String> escolha = new JComboBox<>();
    private final JTextField pessoas = new JTextField("100");
    private List<Cardapio> menus = List.of();

    TelaPedidos(CadastroService cadastro, PedidoService pedidos) {
        super("Alimento", "Por pessoa", "Total necessário", "Unidade");
        this.cadastro = cadastro;
        this.pedidos = pedidos;
        painel.add(linha(campo("Cardápio", escolha, 305), campo("Pessoas", pessoas, 120),
                botao("Simular", () -> processar(false)), botao("Salvar pedido", () -> processar(true))),
                BorderLayout.NORTH);
        escolha.addActionListener(e -> limpar());
        pessoas.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { limpar(); }
            public void removeUpdate(DocumentEvent e) { limpar(); }
            public void changedUpdate(DocumentEvent e) { limpar(); }
        });
    }

    private void limpar() {
        modelo.setRowCount(0);
        status.setText("Use Simular para conferir os totais antes de salvar.");
    }

    private void processar(boolean salvar) {
        int indice = escolha.getSelectedIndex();
        if (indice < 0) throw new IllegalArgumentException("Cadastre primeiro um cardápio.");
        int id = menus.get(indice).id();
        int n = inteiro(pessoas);
        if (salvar) {
            executar(() -> pedidos.gerar(id, n), p -> {
                mostrarItens(p.itens());
                status.setText("Pedido " + p.id().toString().substring(0, 8) + " salvo no histórico.");
            });
        } else {
            executar(() -> pedidos.simular(id, n), itens -> {
                mostrarItens(itens);
                status.setText("Simulação para " + n + " pessoas. O pedido ainda não foi salvo.");
            });
        }
    }

    @Override void atualizar() {
        executar(cadastro::cardapios, lista -> {
            menus = lista;
            escolha.removeAllItems();
            for (var c : lista) escolha.addItem(c.id() + " · " + c.nome());
            limpar();
            if (lista.isEmpty()) status.setText("Comece cadastrando os alimentos e um cardápio.");
        });
    }
}
