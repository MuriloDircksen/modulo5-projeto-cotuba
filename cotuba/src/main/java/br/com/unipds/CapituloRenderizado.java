package br.com.unipds;

import java.util.Objects;

public record CapituloRenderizado(TituloDoCapitulo titulo, ConteudoHtml conteudo) {

    public CapituloRenderizado {
        Objects.requireNonNull(titulo, "O título do capítulo é obrigatório.");
        Objects.requireNonNull(conteudo, "O conteúdo do capítulo é obrigatório.");
    }
}
