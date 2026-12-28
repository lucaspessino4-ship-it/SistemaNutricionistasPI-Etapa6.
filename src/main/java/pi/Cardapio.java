package pi;

import java.util.HashSet;
import java.util.List;

public record Cardapio(int id, String nome, String descricao, List<ItemCardapio> itens) {
    public Cardapio {
        Campos.positivo(id, "Código do cardápio");
        nome = Campos.texto(nome, "Cardápio", 100);
        descricao = descricao == null ? "" : descricao.strip();
        if (descricao.length() > 255) throw new IllegalArgumentException("Descrição muito longa.");
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Inclua pelo menos um alimento.");
        }
        var codigos = new HashSet<Integer>();
        for (var item : itens) {
            if (item == null || !codigos.add(item.alimento().id())) {
                throw new IllegalArgumentException("Há uma porção ausente ou um alimento repetido.");
            }
        }
        itens = List.copyOf(itens);
    }
}
