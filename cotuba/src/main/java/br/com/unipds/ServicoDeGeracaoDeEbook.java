package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.UnsatisfiedResolutionException;
import jakarta.inject.Inject;

import java.nio.file.Path;

@ApplicationScoped
public class ServicoDeGeracaoDeEbook {

    private final RepositorioDeCapitulos repositorio;
    private final RenderizadorDeMarkdown renderizador;
    private final PreparadorDeSaida preparador;
    private final CarregadorDePropriedades carregadorDePropriedades;
    private final Instance<GeradorEbook> geradores;

    @Inject
    public ServicoDeGeracaoDeEbook(RepositorioDeCapitulos repositorio,
                                   RenderizadorDeMarkdown renderizador,
                                   PreparadorDeSaida preparador,
                                   CarregadorDePropriedades carregadorDePropriedades,
                                   @Any Instance<GeradorEbook> geradores) {
        this.repositorio = repositorio;
        this.renderizador = renderizador;
        this.preparador = preparador;
        this.carregadorDePropriedades = carregadorDePropriedades;
        this.geradores = geradores;
    }

    public void executa(Path diretorioMD, FormatoEbook formato, Path arquivoSaida) {
        GeradorEbook gerador = geradorPara(formato);

        preparador.prepara(arquivoSaida);

        var builder = Ebook.builder()
                .formato(formato)
                .arquivoSaida(arquivoSaida)
                .propriedades(carregadorDePropriedades.carrega(diretorioMD));

        for (CapituloBruto bruto : repositorio.buscaCapitulosBrutos(diretorioMD)) {
            builder.adicionaCapitulo(renderizador.renderiza(bruto));
        }

        gerador.gera(builder.build());
    }

    private GeradorEbook geradorPara(FormatoEbook formato) {
        try {
            return geradores.select(new FormatoDoEbookFilter(formato)).get();
        } catch (UnsatisfiedResolutionException ex) {
            throw new IllegalArgumentException("Não há gerador de ebook para o formato: " + formato, ex);
        }
    }
}
