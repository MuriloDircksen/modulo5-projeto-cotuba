package br.com.unipds.cotuba.adapters.out.disco;

import br.com.unipds.cotuba.ports.out.PreparadorDeSaida;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

@ApplicationScoped
public class PreparadorDeSaidaEmDisco implements PreparadorDeSaida {

    @Override
    public void prepara(Path arquivoSaida) {
        try {
            if (Files.isDirectory(arquivoSaida)) {
                try (Stream<Path> conteudo = Files.walk(arquivoSaida)) {
                    conteudo.sorted(Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                }
            } else {
                Files.deleteIfExists(arquivoSaida);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao preparar o arquivo de saída: " + arquivoSaida.toAbsolutePath(), ex);
        }
    }
}
