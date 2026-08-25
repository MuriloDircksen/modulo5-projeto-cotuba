package br.com.unipds;

import java.nio.file.Path;

public class Main {

    void main(String[] args) {
        int exitCode = executar(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    int executar(String[] args) {

        boolean modoVerboso = false;

        try {
            var opcoes = new LeitorOpcoesCLI();
            opcoes.read(args);
            modoVerboso = opcoes.isModoVerboso();

            Path arquivoSaida = opcoes.getArquivoSaida();

            new ServicoDeGeracaoDeEbook().executa(opcoes.getDiretorioMD(), opcoes.getFormato(), arquivoSaida);

            System.out.println("Arquivo gerado com sucesso: " + arquivoSaida);
            return 0;

        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            if (modoVerboso) {
                System.err.println();
                ex.printStackTrace();
            }
            return 1;
        }
    }

}