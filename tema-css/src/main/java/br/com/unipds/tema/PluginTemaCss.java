package br.com.unipds.tema;

import br.com.unipds.cotuba.plugin.AoRenderizarHtml;

public class PluginTemaCss implements AoRenderizarHtml {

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
}
