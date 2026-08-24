package br.com.unipds;

import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfOutline;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.navigation.PdfExplicitDestination;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.IBlockElement;
import com.itextpdf.layout.element.IElement;
import com.itextpdf.layout.properties.AreaBreakType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GeradorPDF implements GeradorEbook {

    @Override
    public void gera(Ebook ebook) {
        Path arquivoSaida = ebook.arquivoSaida();

        try (var writer = new PdfWriter(Files.newOutputStream(arquivoSaida));
             var pdf = new PdfDocument(writer);
             var pdfDocument = new Document(pdf)) {

            //TODO: definir título e autor para o livro
            pdf.getDocumentInfo().setTitle("Livro");
            pdf.getDocumentInfo().setAuthor("Autor");

            List<Capitulo> capitulos = ebook.capitulos();

            for (int i = 0; i < capitulos.size(); i++) {
                Capitulo capitulo = capitulos.get(i);

                List<IElement> elementos = HtmlConverter.convertToElements(capitulo.html());

                if (pdf.getNumberOfPages() == 0) {
                    pdf.addNewPage();
                }
                PdfOutline sumario = pdf.getOutlines(false);
                if (sumario == null) {
                    pdf.initializeOutlines();
                    sumario = pdf.getOutlines(false);
                }

                PdfOutline entradaDoCapitulo = sumario.addOutline(capitulo.titulo());
                entradaDoCapitulo.addDestination(PdfExplicitDestination.createFit(pdf.getLastPage()));

                for (IElement elemento : elementos) {
                    pdfDocument.add((IBlockElement) elemento);
                }

                boolean ehUltimoCapitulo = i == capitulos.size() - 1;
                if (!ehUltimoCapitulo) {
                    pdfDocument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
                }
            }

        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar PDF: " + arquivoSaida.toAbsolutePath(), ex);
        }
    }
}
