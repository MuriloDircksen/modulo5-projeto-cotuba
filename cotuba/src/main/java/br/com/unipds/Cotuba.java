package br.com.unipds;

import java.nio.file.Path;
import java.util.List;

public class Cotuba {

    private final GeradorEbookFactory geradores = new GeradorEbookFactory();
    private final PreparadorDoArquivoDeSaida preparador = new PreparadorDoArquivoDeSaida();
    private final RenderizadorMDParaHTML renderizador = new RenderizadorMDParaHTML();

    public void executa(Path diretorioMD, String formato, Path arquivoSaida) {
        GeradorEbook gerador = geradores.criar(formato);

        preparador.prepara(arquivoSaida);

        List<Capitulo> capitulos = renderizador.renderiza(diretorioMD);

        gerador.gera(new Ebook(arquivoSaida, capitulos));
    }
}
