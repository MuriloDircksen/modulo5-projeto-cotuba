package br.com.unipds;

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
