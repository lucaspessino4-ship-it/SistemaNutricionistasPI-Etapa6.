package pi;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class CatalogoMemoria implements Catalogo {
    private final Map<Integer, Alimento> alimentos = new TreeMap<>();
    private final Map<Integer, Cardapio> menus = new TreeMap<>();

    @Override
    public synchronized void incluir(Alimento a) {
        if (alimentos.putIfAbsent(a.id(), a) != null) {
            throw new IllegalArgumentException("Código de alimento já utilizado.");
        }
    }

    @Override
    public synchronized void incluir(Cardapio c) {
        for (var i : c.itens()) {
            if (!i.alimento().equals(alimentos.get(i.alimento().id()))) {
                throw new IllegalArgumentException("Alimento não cadastrado.");
            }
        }
        if (menus.putIfAbsent(c.id(), c) != null) {
            throw new IllegalArgumentException("Código de cardápio já utilizado.");
        }
    }

    @Override
    public synchronized List<Alimento> alimentos() { return List.copyOf(alimentos.values()); }

    @Override
    public synchronized List<Cardapio> cardapios() { return List.copyOf(menus.values()); }
}
