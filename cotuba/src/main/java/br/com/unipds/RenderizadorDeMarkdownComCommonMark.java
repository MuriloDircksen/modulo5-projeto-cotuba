package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;

import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

@ApplicationScoped
public class RenderizadorDeMarkdownComCommonMark implements RenderizadorDeMarkdown {

    private static final TituloDoCapitulo TITULO_PADRAO = new TituloDoCapitulo("Capítulo");

    @Override
    public Capitulo adicionaCapituloAoEbook(TextoMarkdown markdown, Ebook ebook) {
        Node document = Parser.builder().build().parse(markdown.conteudo());

        var renderer = HtmlRenderer.builder().build();
        var conteudo = new ConteudoHtml(renderer.render(document));

        return ebook.adicionaCapitulo(extraiTitulo(document), conteudo);
    }

    private TituloDoCapitulo extraiTitulo(Node document) {
        var extrator = new ExtratorDeTitulo();
        document.accept(extrator);
        return extrator.titulo();
    }

    private static class ExtratorDeTitulo extends AbstractVisitor {

        private TituloDoCapitulo titulo;

        @Override
        public void visit(Heading heading) {
            if (titulo == null && heading.getLevel() == 1
                    && heading.getFirstChild() instanceof Text texto
                    && !texto.getLiteral().isBlank()) {
                titulo = new TituloDoCapitulo(texto.getLiteral());
            }
            visitChildren(heading);
        }

        TituloDoCapitulo titulo() {
            return titulo != null ? titulo : TITULO_PADRAO;
        }
    }
}
