module cotuba.application {

    // O contrato exportado daqui é escrito em cima do domínio
    requires transitive cotuba.domain;
    requires transitive cotuba.plugin;
    requires transitive jakarta.cdi;
    requires transitive jakarta.inject;
    requires org.jmolecules.ddd;
    requires org.jmolecules.architecture.layered;

    exports br.com.unipds.cotuba.dto;
    exports br.com.unipds.cotuba.ports.in;
    exports br.com.unipds.cotuba.ports.out;
    exports br.com.unipds.cotuba.support;

    // Quem chama o ServiceLoader declara o que consome.
    uses br.com.unipds.cotuba.plugin.AoFinalizarGeracao;

    // O serviço é detalhe de implementação: não é exportado, mas o CDI precisa
    // instanciá-lo por reflexão
    opens br.com.unipds.cotuba.application;
    opens br.com.unipds.cotuba.ports.in;
    opens br.com.unipds.cotuba.ports.out;
}
