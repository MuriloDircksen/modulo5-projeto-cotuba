module cotuba.html {

    requires cotuba.domain;
    requires cotuba.application;
    requires jakarta.cdi;
    requires org.jmolecules.architecture.layered;

    opens br.com.unipds.cotuba.adapters.out.html;
}
