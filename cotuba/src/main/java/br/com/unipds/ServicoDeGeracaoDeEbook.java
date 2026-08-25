package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.nio.file.Path;

@ApplicationScoped
public class ServicoDeGeracaoDeEbook {

    private final RepositorioDeCapitulos repositorio;
    private final RenderizadorDeMarkdown renderizador;
    private final PreparadorDeSaida preparador;
    private final CarregadorDePropriedades carregadorDePropriedades;
    private final GeradorEbook geradorPDF;
    private final GeradorEbook geradorEPUB;

    @Inject
    public ServicoDeGeracaoDeEbook(RepositorioDeCapitulos repositorio,
                                   RenderizadorDeMarkdown renderizador,
                                   PreparadorDeSaida preparador,
                                   CarregadorDePropriedades carregadorDePropriedades,
                                   @Named("pdf") GeradorEbook geradorPDF,
                                   @Named("epub") GeradorEbook geradorEPUB) {
        this.repositorio = repositorio;
        this.renderizador = renderizador;
        this.preparador = preparador;
        this.carregadorDePropriedades = carregadorDePropriedades;
        this.geradorPDF = geradorPDF;
        this.geradorEPUB = geradorEPUB;
    }

    public void executa(Path diretorioMD, FormatoEbook formato, Path arquivoSaida) {
        GeradorEbook gerador = geradorPara(formato);

        preparador.prepara(arquivoSaida);

        var propriedades = carregadorDePropriedades.carrega(diretorioMD);

        var ebook = new Ebook(formato, arquivoSaida, propriedades);
        for (TextoMarkdown texto : repositorio.buscaTextosDosCapitulos(diretorioMD)) {
            renderizador.adicionaCapituloAoEbook(texto, ebook);
        }

        gerador.gera(ebook);
    }

    private GeradorEbook geradorPara(FormatoEbook formato) {
        return switch (formato) {
            case PDF -> geradorPDF;
            case EPUB -> geradorEPUB;
        };
    }
}
