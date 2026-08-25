package br.com.unipds;

public record TextoMarkdown(String conteudo) {

    public TextoMarkdown {
        if (conteudo == null) {
            throw new IllegalArgumentException("O texto Markdown do capítulo não pode ser nulo.");
        }
    }

    @Override
    public String toString() {
        return conteudo;
    }
}
