package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.Objects;

@ValueObject
public record PropriedadesDoEbook(TituloDoLivro titulo, Autor autor) {

    public static final TituloDoLivro TITULO_PADRAO = new TituloDoLivro("Livro");
    public static final Autor AUTOR_PADRAO = new Autor("Autor");

    public PropriedadesDoEbook {
        Objects.requireNonNull(titulo, "O título do livro é obrigatório.");
        Objects.requireNonNull(autor, "O autor do livro é obrigatório.");
    }

    public static PropriedadesDoEbook padrao() {
        return new PropriedadesDoEbook(TITULO_PADRAO, AUTOR_PADRAO);
    }
}
