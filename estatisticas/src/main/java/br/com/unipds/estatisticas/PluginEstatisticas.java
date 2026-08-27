package br.com.unipds.estatisticas;

import br.com.unipds.cotuba.domain.Capitulo;
import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.plugin.Plugin;

import org.jsoup.Jsoup;

import java.util.ArrayList;
import java.util.Comparator;

public class PluginEstatisticas implements Plugin {

    private static final int PALAVRAS_NO_RANKING = 10;
    private static final int TAMANHO_MINIMO_DA_PALAVRA = 4;

    private static final String SEPARADOR = "[^\\p{L}\\p{N}]+";

    @Override
    public String aposRenderizacao(String html) {
        return html;
    }

    @Override
    public void aposGeracao(Ebook ebook) {
        var contador = new ContadorDePalavras();
        long totalDePalavras = 0;
        long totalDeCaracteres = 0;

        for (Capitulo capitulo : ebook.capitulos()) {
            String texto = Jsoup.parse(capitulo.conteudo().html()).text();
            totalDeCaracteres += texto.length();

            for (String palavra : texto.split(SEPARADOR)) {
                if (palavra.isBlank()) {
                    continue;
                }
                totalDePalavras++;
                if (palavra.length() >= TAMANHO_MINIMO_DA_PALAVRA) {
                    contador.adicionarPalavra(palavra.toLowerCase());
                }
            }
        }

        imprimeRelatorio(ebook, contador, totalDePalavras, totalDeCaracteres);
    }

    private void imprimeRelatorio(Ebook ebook, ContadorDePalavras contador,
                                  long totalDePalavras, long totalDeCaracteres) {
        System.out.println();
        System.out.println("--- Estatísticas do ebook ---");
        System.out.println("Título...........: " + ebook.titulo());
        System.out.println("Autor............: " + ebook.autor());
        System.out.println("Capítulos........: " + ebook.quantidadeDeCapitulos());
        System.out.println("Palavras.........: " + totalDePalavras);
        System.out.println("Caracteres.......: " + totalDeCaracteres);
        System.out.println("Palavras/capítulo: " + totalDePalavras / ebook.quantidadeDeCapitulos());

        System.out.println();
        System.out.println("Palavras mais frequentes (com " + TAMANHO_MINIMO_DA_PALAVRA + "+ letras):");
        var ranking = new ArrayList<ContagemDePalavra>();
        for (ContagemDePalavra contagem : contador) {
            ranking.add(contagem);
        }
        ranking.sort(Comparator.comparingInt(ContagemDePalavra::ocorrencias).reversed()
                .thenComparing(ContagemDePalavra::palavra));

        ranking.stream()
                .limit(PALAVRAS_NO_RANKING)
                .forEach(contagem -> System.out.printf("  %-20s %d%n", contagem.palavra(), contagem.ocorrencias()));
        System.out.println("-----------------------------");
    }
}
