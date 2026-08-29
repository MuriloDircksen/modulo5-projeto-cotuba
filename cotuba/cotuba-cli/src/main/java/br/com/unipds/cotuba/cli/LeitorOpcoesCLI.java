package br.com.unipds.cotuba.cli;

import br.com.unipds.cotuba.domain.FormatoEbook;

import jakarta.enterprise.context.ApplicationScoped;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@ApplicationScoped
public class LeitorOpcoesCLI {

    private Path diretorioMD;
    private FormatoEbook formato;
    private Path arquivoSaida;
    private boolean modoVerboso = false;

    public Path getDiretorioMD() {
        return diretorioMD;
    }

    public FormatoEbook getFormato() {
        return formato;
    }

    public Path getArquivoSaida() {
        return arquivoSaida;
    }

    public boolean isModoVerboso() {
        return modoVerboso;
    }

    public void read (String[] args){
        var options = new Options();

        var opcaoDeDiretorioDosMD = new Option("d", "dir", true,
                "Diretório que contém os arquivos md. Default: diretório atual.");
                options.addOption(opcaoDeDiretorioDosMD);

        var opcaoDeFormatoEbookQualifier = new Option("f", "format", true,
                "Formato de saída do ebook. Pode ser: pdf ou epub. Default: pdf");
                options.addOption(opcaoDeFormatoEbookQualifier);

        var opcaoDeArquivoDeSaida = new Option("o", "output", true,
                "Arquivo de saída do ebook. Default: book.{formato}.");
                options.addOption(opcaoDeArquivoDeSaida);

        var opcaoModoVerboso = new Option("v", "verbose", false,
                "Habilita modo verboso.");
                options.addOption(opcaoModoVerboso);

        CommandLineParser cmdParser = new DefaultParser();
        var ajuda = new HelpFormatter();
        CommandLine cmd;

        try {
            cmd = cmdParser.parse(options, args);
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            ajuda.printHelp("cotuba", options);
            throw new IllegalArgumentException(e.getMessage(), e);
        }

        try {

            String nomeDoDiretorioDosMD = cmd.getOptionValue("dir");

            if (nomeDoDiretorioDosMD != null) {
                diretorioMD = Paths.get(nomeDoDiretorioDosMD);
                if (!Files.isDirectory(diretorioMD)) {
                    throw new IllegalArgumentException(nomeDoDiretorioDosMD + " não é um diretório.");
                }
            } else {
                Path diretorioAtual = Paths.get("");
                diretorioMD = diretorioAtual;
            }

            String nomeDoFormatoEbookQualifier = cmd.getOptionValue("format");

            if (nomeDoFormatoEbookQualifier != null) {
                formato = FormatoEbook.formatoPeloNome(nomeDoFormatoEbookQualifier);
            } else {
                formato = FormatoEbook.PDF;
            }

            String nomeDoArquivoDeSaidaDoEbook = cmd.getOptionValue("output");
            if (nomeDoArquivoDeSaidaDoEbook != null) {
                arquivoSaida = Paths.get(nomeDoArquivoDeSaidaDoEbook);
            } else {
                arquivoSaida = Paths.get("book." + formato.extensao());
            }
            modoVerboso = cmd.hasOption("verbose");
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
}