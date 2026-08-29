module cotuba.md {

    requires cotuba.domain;
    requires cotuba.plugin;
    requires cotuba.application;
    requires org.commonmark;
    requires jakarta.cdi;
    requires org.jmolecules.architecture.layered;

    uses br.com.unipds.cotuba.plugin.AoRenderizarHtml;

    opens br.com.unipds.cotuba.adapters.out.md;
}
