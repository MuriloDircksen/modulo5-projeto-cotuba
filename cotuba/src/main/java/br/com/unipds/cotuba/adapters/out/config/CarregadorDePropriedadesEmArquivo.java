package br.com.unipds.cotuba.adapters.out.config;

import br.com.unipds.cotuba.domain.Autor;
import br.com.unipds.cotuba.domain.PropriedadesDoEbook;
import br.com.unipds.cotuba.domain.TituloDoLivro;
import br.com.unipds.cotuba.ports.out.CarregadorDePropriedades;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@ApplicationScoped
public class CarregadorDePropriedadesEmArquivo implements CarregadorDePropriedades {

    static final String NOME_DO_ARQUIVO = "cotuba.properties";

    private static final String CHAVE_TITULO = "titulo";
    private static final String CHAVE_AUTOR = "autor";

    @Override
    public PropriedadesDoEbook carrega(Path diretorioMD) {
        Path arquivo = diretorioMD.resolve(NOME_DO_ARQUIVO);

        if (!Files.isRegularFile(arquivo)) {
            return PropriedadesDoEbook.padrao();
        }

        Properties propriedades = leArquivo(arquivo);

        return new PropriedadesDoEbook(
                titulo(propriedades, arquivo),
                autor(propriedades, arquivo));
    }

    private Properties leArquivo(Path arquivo) {
        var propriedades = new Properties();
        try (Reader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            propriedades.load(reader);
            return propriedades;
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao ler as propriedades do ebook em " + arquivo.toAbsolutePath(), ex);
        }
    }

    private TituloDoLivro titulo(Properties propriedades, Path arquivo) {
        String valor = propriedades.getProperty(CHAVE_TITULO);
        if (valor == null) {
            return PropriedadesDoEbook.TITULO_PADRAO;
        }
        try {
            return new TituloDoLivro(valor);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(ex.getMessage() + " Verifique a propriedade '" + CHAVE_TITULO + "' em " + arquivo.toAbsolutePath(), ex);
        }
    }

    private Autor autor(Properties propriedades, Path arquivo) {
        String valor = propriedades.getProperty(CHAVE_AUTOR);
        if (valor == null) {
            return PropriedadesDoEbook.AUTOR_PADRAO;
        }
        try {
            return new Autor(valor);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(ex.getMessage() + " Verifique a propriedade '" + CHAVE_AUTOR + "' em " + arquivo.toAbsolutePath(), ex);
        }
    }
}
