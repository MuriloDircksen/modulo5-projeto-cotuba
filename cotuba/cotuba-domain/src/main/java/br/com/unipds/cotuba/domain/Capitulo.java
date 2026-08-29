package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.util.Objects;

@Entity
public class Capitulo {

    @Identity
    private final NumeroDoCapitulo numero;
    private final TituloDoCapitulo titulo;
    private final ConteudoHtml conteudo;

    Capitulo(NumeroDoCapitulo numero, TituloDoCapitulo titulo, ConteudoHtml conteudo) {
        this.numero = Objects.requireNonNull(numero, "O número do capítulo é obrigatório.");
        this.titulo = Objects.requireNonNull(titulo, "O título do capítulo é obrigatório.");
        this.conteudo = Objects.requireNonNull(conteudo, "O conteúdo do capítulo é obrigatório.");
    }

    public NumeroDoCapitulo numero() {
        return numero;
    }

    public TituloDoCapitulo titulo() {
        return titulo;
    }

    public ConteudoHtml conteudo() {
        return conteudo;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        return outro instanceof Capitulo capitulo && numero.equals(capitulo.numero);
    }

    @Override
    public int hashCode() {
        return numero.hashCode();
    }

    @Override
    public String toString() {
        return numero + " - " + titulo;
    }
}
