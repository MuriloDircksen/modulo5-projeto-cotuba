package br.com.unipds;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Stream;

public class RepositorioDeCapitulosEmMarkdown implements RepositorioDeCapitulos {

    private final Path diretorioMD;

    public RepositorioDeCapitulosEmMarkdown(Path diretorioMD) {
        this.diretorioMD = diretorioMD;
    }

    @Override
    public List<TextoMarkdown> buscaTextosDosCapitulos() {
        List<Path> arquivosMD = listaArquivosMD();

        if (arquivosMD.isEmpty()) {
            throw new IllegalStateException("Não foram encontrados capítulos (arquivos .md) no diretório: " + diretorioMD.toAbsolutePath());
        }

        return arquivosMD.stream()
                .map(this::leConteudo)
                .toList();
    }

    private List<Path> listaArquivosMD() {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:**/*.md");

        try (Stream<Path> streamMDs = Files.list(diretorioMD)) {
            return streamMDs
                    .filter(matcher::matches)
                    .sorted()
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro tentando encontrar arquivos .md em " + diretorioMD.toAbsolutePath(), ex);
        }
    }

    private TextoMarkdown leConteudo(Path arquivoMD) {
        try {
            return new TextoMarkdown(Files.readString(arquivoMD));
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao ler o arquivo " + arquivoMD, ex);
        }
    }
}
