package br.com.unipds.cotuba.dto;

import br.com.unipds.cotuba.domain.FormatoEbook;

import java.nio.file.Path;
import java.util.Objects;

public record ComandoDeGeracaoDeEbook(Path diretorioMD, FormatoEbook formato, Path arquivoSaida) {

    public ComandoDeGeracaoDeEbook {
        Objects.requireNonNull(diretorioMD, "O diretório com os arquivos Markdown é obrigatório.");
        Objects.requireNonNull(formato, "O formato do ebook é obrigatório.");
        Objects.requireNonNull(arquivoSaida, "O arquivo de saída do ebook é obrigatório.");
    }
}
