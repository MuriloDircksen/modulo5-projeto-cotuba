package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record ConteudoHtml(String html) {

    public ConteudoHtml {
        if (html == null) {
            throw new IllegalArgumentException("O conteúdo HTML do capítulo não pode ser nulo.");
        }
    }

    public boolean estaVazio() {
        return html.isBlank();
    }

    @Override
    public String toString() {
        return html;
    }
}
