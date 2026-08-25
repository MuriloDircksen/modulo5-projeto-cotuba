package br.com.unipds;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Ebook {

    private final FormatoEbook formato;
    private final Path arquivoSaida;
    private final PropriedadesDoEbook propriedades;
    private final List<Capitulo> capitulos = new ArrayList<>();

    public Ebook(FormatoEbook formato, Path arquivoSaida, PropriedadesDoEbook propriedades) {
        this.formato = Objects.requireNonNull(formato, "O formato do ebook é obrigatório.");
        this.arquivoSaida = Objects.requireNonNull(arquivoSaida, "O arquivo de saída do ebook é obrigatório.");
        this.propriedades = Objects.requireNonNull(propriedades, "As propriedades do ebook são obrigatórias.");
    }

    public TituloDoLivro titulo() {
        return propriedades.titulo();
    }

    public Autor autor() {
        return propriedades.autor();
    }

    public Capitulo adicionaCapitulo(TituloDoCapitulo titulo, ConteudoHtml conteudo) {
        var capitulo = new Capitulo(new NumeroDoCapitulo(capitulos.size() + 1), titulo, conteudo);
        capitulos.add(capitulo);
        return capitulo;
    }

    public List<Capitulo> capitulos() {
        return Collections.unmodifiableList(capitulos);
    }

    public boolean ehPrimeiro(Capitulo capitulo) {
        return !capitulos.isEmpty() && capitulos.getFirst().equals(capitulo);
    }

    public boolean ehUltimo(Capitulo capitulo) {
        return !capitulos.isEmpty() && capitulos.getLast().equals(capitulo);
    }

    public boolean estaVazio() {
        return capitulos.isEmpty();
    }

    public int quantidadeDeCapitulos() {
        return capitulos.size();
    }

    public FormatoEbook formato() {
        return formato;
    }

    public Path arquivoSaida() {
        return arquivoSaida;
    }
}
