package br.com.unipds.cotuba.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@AggregateRoot
public class Ebook {

    private final FormatoEbook formato;

    @Identity
    private final Path arquivoSaida;
    private final PropriedadesDoEbook propriedades;
    private final List<Capitulo> capitulos;

    private Ebook(Builder builder) {
        this.formato = builder.formato;
        this.arquivoSaida = builder.arquivoSaida;
        this.propriedades = builder.propriedades;
        this.capitulos = List.copyOf(builder.capitulos);
    }

    public static Builder builder() {
        return new Builder();
    }

    public FormatoEbook formato() {
        return formato;
    }

    public Path arquivoSaida() {
        return arquivoSaida;
    }

    public TituloDoLivro titulo() {
        return propriedades.titulo();
    }

    public Autor autor() {
        return propriedades.autor();
    }

    public List<Capitulo> capitulos() {
        return capitulos;
    }

    public boolean ehPrimeiro(Capitulo capitulo) {
        return capitulos.getFirst().equals(capitulo);
    }

    public boolean ehUltimo(Capitulo capitulo) {
        return capitulos.getLast().equals(capitulo);
    }

    public int quantidadeDeCapitulos() {
        return capitulos.size();
    }

    public static class Builder {

        private FormatoEbook formato;
        private Path arquivoSaida;
        private PropriedadesDoEbook propriedades;
        private final List<Capitulo> capitulos = new ArrayList<>();

        private Builder() {
        }

        public Builder formato(FormatoEbook formato) {
            this.formato = formato;
            return this;
        }

        public Builder arquivoSaida(Path arquivoSaida) {
            this.arquivoSaida = arquivoSaida;
            return this;
        }

        public Builder propriedades(PropriedadesDoEbook propriedades) {
            this.propriedades = propriedades;
            return this;
        }

        public Builder adicionaCapitulo(TituloDoCapitulo titulo, ConteudoHtml conteudo) {
            capitulos.add(new Capitulo(new NumeroDoCapitulo(capitulos.size() + 1), titulo, conteudo));
            return this;
        }

        public Ebook build() {
            Objects.requireNonNull(formato, "O formato do ebook é obrigatório.");
            Objects.requireNonNull(arquivoSaida, "O arquivo de saída do ebook é obrigatório.");
            Objects.requireNonNull(propriedades, "As propriedades do ebook são obrigatórias.");

            if (capitulos.isEmpty()) {
                throw new IllegalStateException("Um ebook precisa de pelo menos um capítulo.");
            }

            return new Ebook(this);
        }
    }
}
