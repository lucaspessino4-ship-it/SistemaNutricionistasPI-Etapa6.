package pi;

import java.util.List;

public interface ConsultaCardapios {
    List<Cardapio> cardapios();

    default Cardapio buscarCardapio(int id) {
        return cardapios().stream().filter(c -> c.id() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cardápio não encontrado."));
    }
}
