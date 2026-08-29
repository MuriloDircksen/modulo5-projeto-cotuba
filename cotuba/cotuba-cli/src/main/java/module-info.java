module cotuba.cli {

    requires cotuba.domain;
    requires cotuba.application;
    requires jakarta.cdi;
    requires org.apache.commons.cli;
    requires java.logging;
    requires org.jmolecules.architecture.layered;

    requires cotuba.md;
    requires cotuba.config;
    requires cotuba.pdf;
    requires cotuba.epub;
    requires cotuba.html;

    opens br.com.unipds.cotuba.cli;
}
