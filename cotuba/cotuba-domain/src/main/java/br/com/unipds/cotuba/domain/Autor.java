package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Autor(String nome) {

    private static final int TAMANHO_MAXIMO = 100;

    public Autor {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O autor do livro não pode ser vazio.");
        }
        if (nome.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O nome do autor não pode passar de " + TAMANHO_MAXIMO + " caracteres.");
        }
        nome = nome.strip();
    }

    @Override
    public String toString() {
        return nome;
    }
}
