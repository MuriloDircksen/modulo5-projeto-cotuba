package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record TituloDoLivro(String texto) {

    private static final int TAMANHO_MAXIMO = 200;

    public TituloDoLivro {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O título do livro não pode ser vazio.");
        }
        if (texto.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O título do livro não pode passar de " + TAMANHO_MAXIMO + " caracteres.");
        }
        texto = texto.strip();
    }

    @Override
    public String toString() {
        return texto;
    }
}
