package br.com.unipds;

public class GeradorEbookFactory {

    public GeradorEbook criar(String formato) {
        if ("pdf".equals(formato)) {
            return new GeradorPDF();
        }
        if ("epub".equals(formato)) {
            return new GeradorEPUB();
        }
        throw new IllegalArgumentException("Formato do ebook inválido: " + formato);
    }
}
