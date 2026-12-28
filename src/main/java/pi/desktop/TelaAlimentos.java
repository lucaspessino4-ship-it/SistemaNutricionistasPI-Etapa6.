package pi.desktop;

import java.awt.BorderLayout;
import javax.swing.JTextField;
import pi.CadastroService;

final class TelaAlimentos extends Tela {
    private final CadastroService cadastro;
    private final JTextField codigo = new JTextField();
    private final JTextField nome = new JTextField();
    private final JTextField categoria = new JTextField();
    private final JTextField unidade = new JTextField();

    TelaAlimentos(CadastroService cadastro) {
        super("Código", "Alimento", "Categoria", "Unidade");
        this.cadastro = cadastro;
        painel.add(linha(campo("Código", codigo, 85), campo("Nome", nome, 225),
                campo("Categoria", categoria, 180), campo("Unidade", unidade, 100),
                botao("Cadastrar alimento", this::salvar)), BorderLayout.NORTH);
        status.setText("Informe o código e a unidade que será usada nas porções, como kg ou L.");
    }

    private void salvar() {
        int id = inteiro(codigo);
        String n = nome.getText(), cat = categoria.getText(), u = unidade.getText();
        executar(() -> {
            cadastro.cadastrarAlimento(id, n, cat, u);
            return id;
        }, salvo -> {
            for (var c : new JTextField[]{codigo, nome, categoria, unidade}) c.setText("");
            status.setText("Alimento nº " + salvo + " cadastrado.");
            atualizar();
        });
    }

    @Override void atualizar() {
        executar(cadastro::alimentos, lista -> {
            modelo.setRowCount(0);
            for (var a : lista) modelo.addRow(new Object[]{a.id(), a.nome(), a.categoria(), a.unidade()});
        });
    }
}
