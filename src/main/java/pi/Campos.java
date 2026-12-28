package pi;

final class Campos {
    private Campos() {}

    static String texto(String valor, String campo, int limite) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Preencha o campo " + campo + ".");
        }
        String limpo = valor.strip();
        if (limpo.length() > limite) {
            throw new IllegalArgumentException(campo + " aceita até " + limite + " caracteres.");
        }
        return limpo;
    }

    static void positivo(int valor, String campo) {
        if (valor <= 0) throw new IllegalArgumentException(campo + " deve ser maior que zero.");
    }
}
