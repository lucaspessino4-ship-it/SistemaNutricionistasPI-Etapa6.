package pi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class CadastroService {
    public record Porcao(int alimentoId, BigDecimal quantidade) {}

    private final Catalogo catalogo;

    public CadastroService(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    public void cadastrarAlimento(int id, String nome, String categoria, String unidade) {
        catalogo.incluir(new Alimento(id, nome, categoria, unidade));
    }

    public void cadastrarCardapio(int id, String nome, String descricao, List<Porcao> porcoes) {
        if (porcoes == null) throw new IllegalArgumentException("Informe as porções.");
        Map<Integer, Alimento> porCodigo = alimentos().stream()
                .collect(Collectors.toMap(Alimento::id, Function.identity()));
        List<ItemCardapio> itens = porcoes.stream().map(p -> {
            Alimento a = porCodigo.get(p.alimentoId());
            if (a == null) throw new IllegalArgumentException("Alimento não cadastrado.");
            return new ItemCardapio(a, p.quantidade());
        }).toList();
        catalogo.incluir(new Cardapio(id, nome, descricao, itens));
    }

    public List<Alimento> alimentos() { return catalogo.alimentos(); }
    public List<Cardapio> cardapios() { return catalogo.cardapios(); }
}
