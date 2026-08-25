package br.com.unipds;

import java.nio.file.Path;

public interface CarregadorDePropriedades {

    PropriedadesDoEbook carrega(Path diretorioMD);
}
