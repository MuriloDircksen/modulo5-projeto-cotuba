package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public enum FormatoEbook {

    PDF("pdf"),
    EPUB("epub"),
    HTML("html");

    private final String nome;

    FormatoEbook(String nome) {
        this.nome = nome;
    }

    public static FormatoEbook formatoPeloNome(String nome) {
        if (nome != null) {
            for (FormatoEbook formato : values()) {
                if (formato.nome.equalsIgnoreCase(nome)) {
                    return formato;
                }
            }
        }
        throw new IllegalArgumentException("Formato do ebook inválido: " + (nome == null ? null : nome.toLowerCase()));
    }

    public String nome() {
        return nome;
    }

    public String extensao() {
        return nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
