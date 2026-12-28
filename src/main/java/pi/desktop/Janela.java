package pi.desktop;

import java.awt.*;
import javax.swing.*;
import pi.CadastroService;
import pi.PedidoService;

public final class Janela {
    private Janela() {}

    public static void abrir(CadastroService cadastro, PedidoService pedidos, boolean mysql) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("Button.gradient", null);
            var janela = new JFrame("Sistema de Nutricionistas | Projeto Integrador");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            var faixa = new JPanel(new BorderLayout());
            faixa.setBackground(Tela.AZUL);
            faixa.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
            faixa.add(Tela.texto("Pedidos de alimentos", 25, Color.WHITE));
            faixa.add(Tela.texto(mysql ? "MySQL" : "Demonstração em memória", 14, new Color(0xAFE6D5)),
                    BorderLayout.EAST);
            janela.add(faixa, BorderLayout.NORTH);
            var abas = new JTabbedPane();
            abas.setFont(new Font("SansSerif", Font.BOLD, 15));
            Tela[] telas = {new TelaPedidos(cadastro, pedidos), new TelaAlimentos(cadastro),
                    new TelaCardapios(cadastro), new TelaHistorico(pedidos)};
            String[] titulos = {"Pedidos", "Alimentos", "Cardápios", "Histórico"};
            for (int i = 0; i < telas.length; i++) abas.addTab("  " + titulos[i] + "  ", telas[i].painel);
            abas.addChangeListener(e -> telas[abas.getSelectedIndex()].atualizar());
            janela.add(abas);
            janela.setMinimumSize(new Dimension(955, 510));
            janela.setSize(990, 530);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
            telas[0].atualizar();
        });
    }
}
