package br.com.unipds.cotuba.ports.out;

import br.com.unipds.cotuba.domain.PropriedadesDoEbook;

import java.nio.file.Path;

public interface CarregadorDePropriedades {

    PropriedadesDoEbook carrega(Path diretorioMD);
}
