module cotuba.pdf {

    requires cotuba.domain;
    requires cotuba.application;
    requires jakarta.cdi;
    requires org.jmolecules.architecture.layered;

    requires html2pdf;
    requires kernel;
    requires layout;

    opens br.com.unipds.cotuba.adapters.out.pdf;
}
