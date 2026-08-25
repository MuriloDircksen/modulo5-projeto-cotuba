package br.com.unipds;

public record NumeroDoCapitulo(int valor) {

    public NumeroDoCapitulo {
        if (valor < 1) {
            throw new IllegalArgumentException("O número do capítulo deve ser maior ou igual a 1, mas foi " + valor + ".");
        }
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
