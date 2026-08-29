package br.com.unipds.cotuba.cli;

import br.com.unipds.cotuba.dto.ComandoDeGeracaoDeEbook;
import br.com.unipds.cotuba.ports.in.GerarEbook;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;

import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    void main(String[] args) {
        int exitCode = executar(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    int executar(String[] args) {

        boolean modoVerboso = false;

        silenciaLogsDeBootstrapDoCDI();

        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {

            var opcoes = container.select(LeitorOpcoesCLI.class).get();
            opcoes.read(args);
            modoVerboso = opcoes.isModoVerboso();

            Path arquivoSaida = opcoes.getArquivoSaida();

            var gerarEbook = container.select(GerarEbook.class).get();
            gerarEbook.executa(new ComandoDeGeracaoDeEbook(
                    opcoes.getDiretorioMD(), opcoes.getFormato(), arquivoSaida));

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

    private void silenciaLogsDeBootstrapDoCDI() {
        Logger.getLogger("org.jboss.weld").setLevel(Level.WARNING);
    }

}