package br.com.unipds.cotuba.adapters.out.html;

import br.com.unipds.cotuba.domain.Capitulo;
import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.domain.FormatoEbook;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import br.com.unipds.cotuba.support.FormatoEbookQualifier;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@FormatoEbookQualifier(FormatoEbook.HTML)
@ApplicationScoped
public class GeradorSite implements GeradorEbook {

    @Override
    public void gera(Ebook ebook) {
        Path diretorioDoSite = ebook.arquivoSaida();

        try {
            Files.createDirectories(diretorioDoSite);

            for (Capitulo capitulo : ebook.capitulos()) {
                escreve(diretorioDoSite.resolve(nomeDoArquivo(capitulo)), paginaDoCapitulo(ebook, capitulo));
            }

            escreve(diretorioDoSite.resolve("index.html"), paginaDeIndice(ebook));

        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar site: " + diretorioDoSite.toAbsolutePath(), ex);
        }
    }

    private void escreve(Path arquivo, String html) throws IOException {
        Files.writeString(arquivo, html, StandardCharsets.UTF_8);
    }

    private String nomeDoArquivo(Capitulo capitulo) {
        return "capitulo-" + capitulo.numero().valor() + ".html";
    }

    private String paginaDeIndice(Ebook ebook) {
        var sumario = new StringBuilder();
        for (Capitulo capitulo : ebook.capitulos()) {
            sumario.append("      <li><a href=\"%s\">%s</a></li>\n"
                    .formatted(nomeDoArquivo(capitulo), escapa(capitulo.titulo().texto())));
        }

        return """
               <!DOCTYPE html>
               <html lang="pt-BR">
                 <head>
                   <meta charset="utf-8"/>
                   <title>%s</title>
                 </head>
                 <body>
                   <h1>%s</h1>
                   <p>%s</p>
                   <h2>Sumário</h2>
                   <ol>
               %s    </ol>
                 </body>
               </html>
               """.formatted(escapa(ebook.titulo().texto()),
                             escapa(ebook.titulo().texto()),
                             escapa(ebook.autor().nome()),
                             sumario);
    }

    private String paginaDoCapitulo(Ebook ebook, Capitulo capitulo) {
        return """
               <!DOCTYPE html>
               <html lang="pt-BR">
                 <head>
                   <meta charset="utf-8"/>
                   <title>%s</title>
                 </head>
                 <body>
               %s
                   <hr/>
                   <p><a href="index.html">Voltar ao sumário de %s</a></p>
                 </body>
               </html>
               """.formatted(escapa(capitulo.titulo().texto()),
                             capitulo.conteudo().html(),
                             escapa(ebook.titulo().texto()));
    }

    private String escapa(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
