package br.com.unipds.cotuba.application;

import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.domain.FormatoEbook;
import br.com.unipds.cotuba.dto.CapituloBruto;
import br.com.unipds.cotuba.dto.CapituloRenderizado;
import br.com.unipds.cotuba.dto.ComandoDeGeracaoDeEbook;
import br.com.unipds.cotuba.plugin.AoFinalizarGeracao;
import br.com.unipds.cotuba.ports.in.GerarEbook;
import br.com.unipds.cotuba.ports.out.CarregadorDePropriedades;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import br.com.unipds.cotuba.ports.out.PreparadorDeSaida;
import br.com.unipds.cotuba.ports.out.RenderizadorDeMarkdown;
import br.com.unipds.cotuba.ports.out.RepositorioDeCapitulos;
import br.com.unipds.cotuba.support.FormatoEbookFilter;

import org.jmolecules.ddd.annotation.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.UnsatisfiedResolutionException;
import jakarta.inject.Inject;

import java.util.ServiceLoader;

@Service
@ApplicationScoped
public class ServicoDeGeracaoDeEbook implements GerarEbook {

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

    @Override
    public void executa(ComandoDeGeracaoDeEbook comando) {
        GeradorEbook gerador = geradorPara(comando.formato());

        preparador.prepara(comando.arquivoSaida());

        var builder = Ebook.builder()
                .formato(comando.formato())
                .arquivoSaida(comando.arquivoSaida())
                .propriedades(carregadorDePropriedades.carrega(comando.diretorioMD()));

        for (CapituloBruto bruto : repositorio.buscaCapitulosBrutos(comando.diretorioMD())) {
            CapituloRenderizado renderizado = renderizador.renderiza(bruto);
            builder.adicionaCapitulo(renderizado.titulo(), renderizado.conteudo());
        }

        Ebook ebook = builder.build();
        gerador.gera(ebook);

        for (AoFinalizarGeracao plugin : ServiceLoader.load(AoFinalizarGeracao.class)) {
            plugin.aposGeracao(ebook);
        }
    }

    private GeradorEbook geradorPara(FormatoEbook formato) {
        try {
            return geradores.select(new FormatoEbookFilter(formato)).get();
        } catch (UnsatisfiedResolutionException ex) {
            throw new IllegalArgumentException("Não há gerador de ebook para o formato: " + formato, ex);
        }
    }
}
