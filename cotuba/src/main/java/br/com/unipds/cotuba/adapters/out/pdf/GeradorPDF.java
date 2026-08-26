package br.com.unipds.cotuba.adapters.out.pdf;

import br.com.unipds.cotuba.domain.Capitulo;
import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.domain.FormatoEbook;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import br.com.unipds.cotuba.support.FormatoEbookQualifier;

import jakarta.enterprise.context.ApplicationScoped;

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

@FormatoEbookQualifier(FormatoEbook.PDF)
@ApplicationScoped
public class GeradorPDF implements GeradorEbook {

    @Override
    public void gera(Ebook ebook) {
        Path arquivoSaida = ebook.arquivoSaida();

        try (var writer = new PdfWriter(Files.newOutputStream(arquivoSaida));
             var pdf = new PdfDocument(writer);
             var pdfDocument = new Document(pdf)) {

            pdf.getDocumentInfo().setTitle(ebook.titulo().texto());
            pdf.getDocumentInfo().setAuthor(ebook.autor().nome());

            for (Capitulo capitulo : ebook.capitulos()) {

                List<IElement> elementos = HtmlConverter.convertToElements(capitulo.conteudo().html());

                if (pdf.getNumberOfPages() == 0) {
                    pdf.addNewPage();
                }
                PdfOutline sumario = pdf.getOutlines(false);
                if (sumario == null) {
                    pdf.initializeOutlines();
                    sumario = pdf.getOutlines(false);
                }

                PdfOutline entradaDoCapitulo = sumario.addOutline(capitulo.titulo().texto());
                entradaDoCapitulo.addDestination(PdfExplicitDestination.createFit(pdf.getLastPage()));

                for (IElement elemento : elementos) {
                    pdfDocument.add((IBlockElement) elemento);
                }

                if (!ebook.ehUltimo(capitulo)) {
                    pdfDocument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
                }
            }

        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar PDF: " + arquivoSaida.toAbsolutePath(), ex);
        }
    }
}
