package br.com.unipds.cotuba.adapters.out.md;

import br.com.unipds.cotuba.dto.CapituloBruto;
import br.com.unipds.cotuba.ports.out.RepositorioDeCapitulos;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Stream;

@ApplicationScoped
public class RepositorioDeCapitulosEmMarkdown implements RepositorioDeCapitulos {

    @Override
    public List<CapituloBruto> buscaCapitulosBrutos(Path diretorioMD) {
        List<Path> arquivosMD = listaArquivosMD(diretorioMD);

        if (arquivosMD.isEmpty()) {
            throw new IllegalStateException("Não foram encontrados capítulos (arquivos .md) no diretório: " + diretorioMD.toAbsolutePath());
        }

        return arquivosMD.stream()
                .map(this::leConteudo)
                .toList();
    }

    private List<Path> listaArquivosMD(Path diretorioMD) {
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

    private CapituloBruto leConteudo(Path arquivoMD) {
        try {
            return new CapituloBruto(arquivoMD, Files.readString(arquivoMD));
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao ler o arquivo " + arquivoMD, ex);
        }
    }
}
