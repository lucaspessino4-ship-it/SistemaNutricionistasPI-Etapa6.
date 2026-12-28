package pi.desktop;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import pi.Alimento;
import pi.CadastroService;
import pi.CadastroService.Porcao;
import pi.ItemCardapio;

final class TelaCardapios extends Tela {
    private final CadastroService cadastro;
    private final JTextField codigo = new JTextField();
    private final JTextField nome = new JTextField();
    private final JTextField descricao = new JTextField();
    private final JComboBox<String> escolha = new JComboBox<>();
    private final JTextField quantidade = new JTextField();
    private final List<Porcao> rascunho = new ArrayList<>();
    private List<Alimento> alimentos = List.of();

    TelaCardapios(CadastroService cadastro) {
        super("Alimento", "Por pessoa", "Unidade");
        this.cadastro = cadastro;
        var topo = new JPanel(new GridLayout(2, 1, 0, 6));
        topo.setOpaque(false);
        topo.add(linha(campo("Código", codigo, 85), campo("Cardápio", nome, 255),
                campo("Descrição", descricao, 445)));
        topo.add(linha(campo("Alimento", escolha, 225), campo("Por pessoa", quantidade, 115),
                botao("Adicionar", this::adicionar), botao("Retirar último", this::retirar),
                botao("Salvar cardápio", this::salvar)));
        painel.add(topo, BorderLayout.NORTH);
        status.setText("Exemplo de porção para 80 g de arroz na unidade kg — digite 0,080.");
    }

    private void adicionar() {
        int indice = escolha.getSelectedIndex();
        if (indice < 0) throw new IllegalArgumentException("Cadastre primeiro um alimento.");
        var a = alimentos.get(indice);
        String entrada = quantidade.getText().strip().replace(',', '.');
        if (!entrada.matches("[0-9]+([.][0-9]+)?")) {
            throw new IllegalArgumentException("Informe a porção como 0,080 ou 0.080.");
        }
        var item = new ItemCardapio(a, new BigDecimal(entrada));
        rascunho.add(new Porcao(a.id(), item.perCapita()));
        modelo.addRow(new Object[]{a.nome(), decimal(item.perCapita()), a.unidade()});
        quantidade.setText("");
        status.setText("Revise as porções antes de salvar.");
    }

    private void retirar() {
        if (rascunho.isEmpty()) return;
        int pos = rascunho.size() - 1;
        rascunho.remove(pos);
        modelo.removeRow(pos);
    }

    private void salvar() {
        int id = inteiro(codigo);
        String n = nome.getText(), d = descricao.getText();
        var itens = List.copyOf(rascunho);
        executar(() -> {
            cadastro.cadastrarCardapio(id, n, d, itens);
            return id;
        }, salvo -> {
            for (var c : new JTextField[]{codigo, nome, descricao, quantidade}) c.setText("");
            rascunho.clear();
            modelo.setRowCount(0);
            status.setText("Cardápio nº " + salvo + " disponível em Pedidos.");
        });
    }

    @Override void atualizar() {
        executar(cadastro::alimentos, lista -> {
            alimentos = lista;
            escolha.removeAllItems();
            for (var a : lista) escolha.addItem(a.id() + " · " + a.nome() + " (" + a.unidade() + ")");
        });
    }
}
