package br.com.unipds.cotuba.support;

import br.com.unipds.cotuba.domain.FormatoEbook;

import jakarta.enterprise.util.AnnotationLiteral;

public class FormatoEbookFilter extends AnnotationLiteral<FormatoEbookQualifier> implements FormatoEbookQualifier {

    private final FormatoEbook formato;

    public FormatoEbookFilter(FormatoEbook formato) {
        this.formato = formato;
    }

    @Override
    public FormatoEbook value() {
        return formato;
    }
}
