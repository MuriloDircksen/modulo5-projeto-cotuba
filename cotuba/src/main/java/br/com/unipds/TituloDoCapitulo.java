package br.com.unipds;

public record TituloDoCapitulo(String texto) {

    public TituloDoCapitulo {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O título do capítulo não pode ser vazio.");
        }
    }

    @Override
    public String toString() {
        return texto;
    }
}
