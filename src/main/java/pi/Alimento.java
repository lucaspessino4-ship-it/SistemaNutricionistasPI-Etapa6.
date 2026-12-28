package pi;

public record Alimento(int id, String nome, String categoria, String unidade) {
    public Alimento {
        Campos.positivo(id, "Código do alimento");
        nome = Campos.texto(nome, "Nome", 100);
        categoria = Campos.texto(categoria, "Categoria", 80);
        unidade = Campos.texto(unidade, "Unidade", 20);
    }
}
