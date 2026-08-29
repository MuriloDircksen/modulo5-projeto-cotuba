module cotuba.epub {

    requires cotuba.domain;
    requires cotuba.application;
    requires jakarta.cdi;
    requires org.jmolecules.architecture.layered;

    requires epublib.core;

    opens br.com.unipds.cotuba.adapters.out.epub;
}
