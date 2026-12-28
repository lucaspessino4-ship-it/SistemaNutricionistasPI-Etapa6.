package pi;

import java.util.List;

/** A inclusão de um cardápio e suas porções é indivisível. */
public interface Catalogo extends ConsultaCardapios {
    List<Alimento> alimentos();
    void incluir(Alimento alimento);
    void incluir(Cardapio cardapio);
}
