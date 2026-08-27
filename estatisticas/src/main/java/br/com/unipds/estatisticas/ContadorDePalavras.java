package br.com.unipds.estatisticas;

import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

public class ContadorDePalavras implements Iterable<ContagemDePalavra> {

    private final Map<String, Integer> contagemPorPalavra = new TreeMap<>();

    public void adicionarPalavra(String palavra) {
        contagemPorPalavra.merge(palavra, 1, Integer::sum);
    }

    @Override
    public Iterator<ContagemDePalavra> iterator() {
        return contagemPorPalavra.entrySet().stream()
                .map(entrada -> new ContagemDePalavra(entrada.getKey(), entrada.getValue()))
                .iterator();
    }
}
