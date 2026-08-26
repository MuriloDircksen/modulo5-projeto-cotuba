package br.com.unipds.cotuba.dto;

import java.nio.file.Path;
import java.util.Objects;

public record CapituloBruto(Path arquivo, String markdown) {

    public CapituloBruto {
        Objects.requireNonNull(arquivo, "O arquivo de origem do capítulo é obrigatório.");
        Objects.requireNonNull(markdown, "O texto Markdown do capítulo não pode ser nulo.");
    }

    @Override
    public String toString() {
        return arquivo.toString();
    }
}
