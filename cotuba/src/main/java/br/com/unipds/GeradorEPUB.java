package br.com.unipds;

import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.GuideReference;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GeradorEPUB implements GeradorEbook {

    @Override
    public void gera(Ebook ebook) {
        Path arquivoSaida = ebook.arquivoSaida();

        try {
            var epub = new Book();

            //TODO: definir título e autor para o livro
            epub.getMetadata().addTitle("Livro");
            epub.getMetadata().addAuthor(new Author("Autor"));

            boolean ehPrimeiroCapitulo = true;

            for (Capitulo capitulo : ebook.capitulos()) {
                var recurso = new Resource(xhtmlDo(capitulo).getBytes(StandardCharsets.UTF_8), MediatypeService.XHTML);
                epub.addSection(capitulo.titulo(), recurso);

                if (ehPrimeiroCapitulo) {
                    epub.getGuide().addReference(new GuideReference(recurso, "text", "Start Reading"));
                    ehPrimeiroCapitulo = false;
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
               """.formatted(capitulo.titulo(), capitulo.html());
    }
}
