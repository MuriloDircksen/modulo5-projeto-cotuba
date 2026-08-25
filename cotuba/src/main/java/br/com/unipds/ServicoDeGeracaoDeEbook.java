package br.com.unipds;

import java.nio.file.Path;

public class ServicoDeGeracaoDeEbook {

    private final GeradorEbookFactory geradores = new GeradorEbookFactory();
    private final PreparadorDoArquivoDeSaida preparador = new PreparadorDoArquivoDeSaida();
    private final ServicoDeRenderizacaoDeMarkdown renderizador = new ServicoDeRenderizacaoDeMarkdown();

    public void executa(Path diretorioMD, FormatoEbook formato, Path arquivoSaida) {
        GeradorEbook gerador = geradores.criar(formato);

        preparador.prepara(arquivoSaida);

        RepositorioDeCapitulos repositorio = new RepositorioDeCapitulosEmMarkdown(diretorioMD);

        var ebook = new Ebook(formato, arquivoSaida);
        for (TextoMarkdown texto : repositorio.buscaTextosDosCapitulos()) {
            renderizador.adicionaCapituloAoEbook(texto, ebook);
        }

        gerador.gera(ebook);
    }
}
