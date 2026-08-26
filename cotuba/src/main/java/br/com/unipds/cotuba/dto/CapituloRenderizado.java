package br.com.unipds.cotuba.dto;

import br.com.unipds.cotuba.domain.ConteudoHtml;
import br.com.unipds.cotuba.domain.TituloDoCapitulo;

import java.util.Objects;

public record CapituloRenderizado(TituloDoCapitulo titulo, ConteudoHtml conteudo) {

    public CapituloRenderizado {
        Objects.requireNonNull(titulo, "O título do capítulo é obrigatório.");
        Objects.requireNonNull(conteudo, "O conteúdo do capítulo é obrigatório.");
    }
}
