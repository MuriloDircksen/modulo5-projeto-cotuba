package br.com.unipds.cotuba.ports.out;

import java.nio.file.Path;

public interface PreparadorDeSaida {

    void prepara(Path arquivoSaida);
}
