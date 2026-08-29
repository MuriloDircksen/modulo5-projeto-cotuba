package br.com.unipds.cotuba.adapters.out.epub;

import br.com.unipds.cotuba.domain.Capitulo;
import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.domain.FormatoEbook;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import br.com.unipds.cotuba.support.FormatoEbookQualifier;

import jakarta.enterprise.context.ApplicationScoped;

import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.GuideReference;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@FormatoEbookQualifier(FormatoEbook.EPUB)
@ApplicationScoped
public class GeradorEPUB implements GeradorEbook {

    @Override
    public void gera(Ebook ebook) {
        Path arquivoSaida = ebook.arquivoSaida();

        try {
            var epub = new Book();

            epub.getMetadata().addTitle(ebook.titulo().texto());
            epub.getMetadata().addAuthor(new Author(ebook.autor().nome()));

            for (Capitulo capitulo : ebook.capitulos()) {
                var recurso = new Resource(xhtmlDo(capitulo).getBytes(StandardCharsets.UTF_8), MediatypeService.XHTML);
                epub.addSection(capitulo.titulo().texto(), recurso);

                if (ebook.ehPrimeiro(capitulo)) {
                    epub.getGuide().addReference(new GuideReference(recurso, "text", "Start Reading"));
                }
            }

            try (var saida = Files.newOutputStream(arquivoSaida)) {
                new EpubWriter().write(epub, saida);
            }

        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar EPUB: " + arquivoSaida.toAbsolutePath(), ex);
        }
    }

    private String xhtmlDo(Capitulo capitulo) {
        return """
               <html xmlns="http://www.w3.org/1999/xhtml">
                 <head>
                   <title>%s</title>
                 </head>
                 <body>
                   %s
                 </body>
               </html>
               """.formatted(capitulo.titulo().texto(), capitulo.conteudo().html());
    }
}
