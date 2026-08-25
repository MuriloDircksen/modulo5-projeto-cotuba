package br.com.unipds;

import jakarta.enterprise.util.AnnotationLiteral;

public class FormatoDoEbookFilter extends AnnotationLiteral<FormatoDoEbook> implements FormatoDoEbook {

    private final FormatoEbook formato;

    private FormatoDoEbookFilter(FormatoEbook formato) {
        this.formato = formato;
    }

    @Override
    public FormatoEbook value() {
        return formato;
    }
}
