package pi.desktop;

import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import pi.ItemPedido;

/** Componentes e tratamento de eventos compartilhados pelas abas. */
abstract class Tela {
    static final Color VERDE = new Color(0x06695D);
    static final Color AZUL = new Color(0x183844);
    static final Color GELO = new Color(0xF0F6F5);
    final JPanel painel = new JPanel(new BorderLayout(10, 16));
    final JLabel status = texto(" ", 14, VERDE);
    final DefaultTableModel modelo;

    Tela(String... colunas) {
        painel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        painel.setBackground(GELO);
        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int l, int c) { return false; }
        };
        var tabela = new JTable(modelo);
        tabela.setRowHeight(40);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 15));
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(new Color(0xDEE8E6));
        tabela.setSelectionBackground(new Color(0xD1EDE5));
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        var rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(Color.WHITE);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(0xCFDFDB)));
        painel.add(rolagem);
        painel.add(status, BorderLayout.SOUTH);
    }

    abstract void atualizar();

    static JLabel texto(String nome, int tamanho, Color cor) {
        var label = new JLabel(nome);
        label.setFont(new Font("SansSerif", Font.BOLD, tamanho));
        label.setForeground(cor);
        return label;
    }

    static JPanel linha(JComponent... filhos) {
        var p = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 4));
        p.setOpaque(false);
        for (var filho : filhos) p.add(filho);
        return p;
    }

    static JPanel campo(String titulo, JComponent entrada, int largura) {
        var p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        entrada.setPreferredSize(new Dimension(largura, 35));
        entrada.setFont(new Font("SansSerif", Font.PLAIN, 14));
        var nome = texto(titulo, 13, AZUL);
        nome.setLabelFor(entrada);
        p.add(nome, BorderLayout.NORTH);
        p.add(entrada);
        return p;
    }

    JButton botao(String nome, Runnable acao) {
        var b = new JButton(nome);
        b.setBackground(VERDE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        b.addActionListener(e -> {
            try {
                acao.run();
            } catch (IllegalArgumentException ex) {
                erro(ex);
            }
        });
        return b;
    }

    static int inteiro(JTextField campo) {
        try {
            return Integer.parseInt(campo.getText().strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um número inteiro.");
        }
    }

    static String decimal(Number valor) {
        return NumberFormat.getInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

    void mostrarItens(java.util.List<ItemPedido> itens) {
        modelo.setRowCount(0);
        for (var i : itens) {
            modelo.addRow(new Object[]{i.alimento().nome(), decimal(i.porcao().perCapita()),
                    decimal(i.total()), i.alimento().unidade()});
        }
    }

    private void erro(Throwable causa) {
        JOptionPane.showMessageDialog(painel, causa.getMessage(), "Verifique os dados", JOptionPane.WARNING_MESSAGE);
    }

    // JDBC é executado fora da fila gráfica. Os componentes são atualizados somente no EDT.
    <T> void executar(Supplier<T> tarefa, Consumer<T> concluir) {
        var janela = SwingUtilities.getWindowAncestor(painel);
        janela.setEnabled(false);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() { return tarefa.get(); }

            @Override protected void done() {
                janela.setEnabled(true);
                try {
                    concluir.accept(get());
                } catch (ExecutionException e) {
                    erro(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
