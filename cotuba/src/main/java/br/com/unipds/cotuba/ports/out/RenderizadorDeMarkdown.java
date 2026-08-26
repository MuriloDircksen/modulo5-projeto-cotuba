package br.com.unipds.cotuba.ports.out;

import br.com.unipds.cotuba.dto.CapituloBruto;
import br.com.unipds.cotuba.dto.CapituloRenderizado;

public interface RenderizadorDeMarkdown {

    CapituloRenderizado renderiza(CapituloBruto bruto);
}
