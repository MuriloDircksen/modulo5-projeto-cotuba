module cotuba.estatisticas {

    requires cotuba.plugin;
    requires org.jsoup;

    provides br.com.unipds.cotuba.plugin.AoFinalizarGeracao
            with br.com.unipds.estatisticas.PluginEstatisticas;
}
