package br.com.unipds.tema;

import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.plugin.Plugin;

public class PluginTemaCss implements Plugin {

    private static final String TEMA = """
                                       <style>
                                         h1 { color: #08427B; border-bottom: 2px solid #438DD5; }
                                         h2 { color: #1168BD; }
                                         body { font-family: Georgia, serif; line-height: 1.6; }
                                         code { background: #EEEEEE; padding: 2px 4px; }
                                       </style>
                                       """;

    @Override
    public String aposRenderizacao(String html) {
        return TEMA + html;
    }

    @Override
    public void aposGeracao(Ebook ebook) {
    }
}
