package br.com.unipds;


public class GeradorEbookFactory {

    public GeradorEbook criar(FormatoEbook formato) {
        return switch (formato) {
            case PDF -> new GeradorPDF();
            case EPUB -> new GeradorEPUB();
        };
    }
}
