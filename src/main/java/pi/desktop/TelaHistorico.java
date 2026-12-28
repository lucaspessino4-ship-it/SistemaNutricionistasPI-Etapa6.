package pi.desktop;

import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JComboBox;
import pi.Pedido;
import pi.PedidoService;

final class TelaHistorico extends Tela {
    private final PedidoService pedidos;
    private final JComboBox<String> escolha = new JComboBox<>();
    private List<Pedido> historico = List.of();

    TelaHistorico(PedidoService pedidos) {
        super("Alimento", "Por pessoa", "Total solicitado", "Unidade");
        this.pedidos = pedidos;
        painel.add(linha(campo("Pedidos registrados", escolha, 610), botao("Atualizar", this::atualizar)),
                BorderLayout.NORTH);
        escolha.addActionListener(e -> {
            int indice = escolha.getSelectedIndex();
            if (indice >= 0) {
                Pedido p = historico.get(indice);
                mostrarItens(p.itens());
                status.setText("Identificador do pedido   " + p.id());
            }
        });
    }

    @Override void atualizar() {
        executar(pedidos::consultar, lista -> {
            historico = lista;
            modelo.setRowCount(0);
            escolha.removeAllItems();
            status.setText("Nenhum pedido registrado.");
            var formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (var p : lista) {
                escolha.addItem(p.data().format(formato) + "   ·   " + p.cardapio().nome()
                        + "   ·   " + p.pessoas() + " pessoas   ·   " + p.id().toString().substring(0, 8));
            }
            if (!lista.isEmpty()) escolha.setSelectedIndex(lista.size() - 1);
        });
    }
}
