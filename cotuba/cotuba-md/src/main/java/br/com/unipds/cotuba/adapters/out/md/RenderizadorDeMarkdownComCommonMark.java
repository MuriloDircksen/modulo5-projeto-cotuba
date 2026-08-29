package br.com.unipds.cotuba.adapters.out.md;

import br.com.unipds.cotuba.domain.ConteudoHtml;
import br.com.unipds.cotuba.domain.TituloDoCapitulo;
import br.com.unipds.cotuba.dto.CapituloBruto;
import br.com.unipds.cotuba.dto.CapituloRenderizado;
import br.com.unipds.cotuba.plugin.AoRenderizarHtml;
import br.com.unipds.cotuba.ports.out.RenderizadorDeMarkdown;

import jakarta.enterprise.context.ApplicationScoped;

import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.ServiceLoader;

@ApplicationScoped
public class RenderizadorDeMarkdownComCommonMark implements RenderizadorDeMarkdown {

    private static final TituloDoCapitulo TITULO_PADRAO = new TituloDoCapitulo("Capítulo");

    @Override
    public CapituloRenderizado renderiza(CapituloBruto bruto) {
        Node document = Parser.builder().build().parse(bruto.markdown());

        var renderer = HtmlRenderer.builder().build();
        var conteudo = new ConteudoHtml(aplicaPlugins(renderer.render(document)));

        return new CapituloRenderizado(extraiTitulo(document), conteudo);
    }

    private String aplicaPlugins(String html) {
        for (AoRenderizarHtml plugin : ServiceLoader.load(AoRenderizarHtml.class)) {
            html = plugin.aposRenderizacao(html);
        }
        return html;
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
