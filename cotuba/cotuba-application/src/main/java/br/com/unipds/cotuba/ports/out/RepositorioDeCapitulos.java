package br.com.unipds.cotuba.ports.out;

import br.com.unipds.cotuba.dto.CapituloBruto;

import org.jmolecules.ddd.annotation.Repository;

import java.nio.file.Path;
import java.util.List;

@Repository
public interface RepositorioDeCapitulos {

    List<CapituloBruto> buscaCapitulosBrutos(Path diretorioMD);
}
