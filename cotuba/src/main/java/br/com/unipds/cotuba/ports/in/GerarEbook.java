package br.com.unipds.cotuba.ports.in;

import br.com.unipds.cotuba.dto.ComandoDeGeracaoDeEbook;

public interface GerarEbook {

    void executa(ComandoDeGeracaoDeEbook comando);
}
