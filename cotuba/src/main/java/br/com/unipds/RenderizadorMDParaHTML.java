package br.com.unipds;

import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Stream;

public class RenderizadorMDParaHTML {

    private static final String TITULO_PADRAO = "Capítulo";

    public List<Capitulo> renderiza(Path diretorioMD) {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:**/*.md");

        List<Capitulo> capitulos;
        try (Stream<Path> streamMDs = Files.list(diretorioMD)) {
            capitulos = streamMDs
                    .filter(matcher::matches)
                    .sorted()
                    .map(this::renderizaCapitulo)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro tentando encontrar arquivos .md em " + diretorioMD.toAbsolutePath(), ex);
        }

        if (capitulos.isEmpty()) {
            throw new IllegalStateException("Não foram encontrados capítulos (arquivos .md) no diretório: " + diretorioMD.toAbsolutePath());
        }

        return capitulos;
    }

    private Capitulo renderizaCapitulo(Path arquivoMD) {
        Node document = parseia(arquivoMD);

        try {
            HtmlRenderer renderer = HtmlRenderer.builder().build();
            return new Capitulo(extraiTitulo(document), renderer.render(document));
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao renderizar para HTML o arquivo " + arquivoMD, ex);
        }
    }

    private Node parseia(Path arquivoMD) {
        Parser parser = Parser.builder().build();
        try {
            return parser.parseReader(Files.newBufferedReader(arquivoMD));
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao fazer parse do arquivo " + arquivoMD, ex);
        }
    }

    private String extraiTitulo(Node document) {
        var extrator = new ExtratorDeTitulo();
        document.accept(extrator);
        return extrator.titulo();
    }

    private static class ExtratorDeTitulo extends AbstractVisitor {

        private String titulo;

        @Override
        public void visit(Heading heading) {
            if (titulo == null && heading.getLevel() == 1
                    && heading.getFirstChild() instanceof Text texto) {
                titulo = texto.getLiteral();
            }
            visitChildren(heading);
        }

        String titulo() {
            return titulo != null ? titulo : TITULO_PADRAO;
        }
    }
}
