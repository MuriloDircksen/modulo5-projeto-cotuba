package br.com.unipds.cotuba;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(packages = "br.com.unipds.cotuba", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String DOMAIN = "br.com.unipds.cotuba.domain..";
    private static final String APPLICATION = "br.com.unipds.cotuba.application..";
    private static final String DTO = "br.com.unipds.cotuba.dto..";
    private static final String CASO_DE_USO = "br.com.unipds.cotuba.application";
    private static final String PORTS_IN = "br.com.unipds.cotuba.ports.in..";
    private static final String PORTS_OUT = "br.com.unipds.cotuba.ports.out..";
    private static final String PLUGIN = "br.com.unipds.cotuba.plugin..";
    private static final String CLI = "br.com.unipds.cotuba.cli..";
    private static final String ADAPTERS_OUT = "br.com.unipds.cotuba.adapters.out..";

    @ArchTest
    static final ArchRule dddRules = JMoleculesDddRules.all();

    @ArchTest
    static final ArchRule layering = JMoleculesArchitectureRules.ensureLayering()
            .ignoreDependency(resideInAPackage(ADAPTERS_OUT), resideInAnyPackage(DOMAIN, PORTS_OUT, PLUGIN, DTO));

    @ArchTest
    static final ArchRule oHexagonoNaoConheceOsAdaptadores = noClasses()
            .that().resideInAnyPackage(DOMAIN, APPLICATION, PORTS_IN, PORTS_OUT, PLUGIN, DTO)
            .should().dependOnClassesThat().resideInAnyPackage(CLI, ADAPTERS_OUT);

    @ArchTest
    static final ArchRule adaptadoresSoEntramPelaPorta = noClasses()
            .that().resideInAnyPackage(CLI, ADAPTERS_OUT)
            .should().dependOnClassesThat().resideInAPackage(CASO_DE_USO);

    @ArchTest
    static final ArchRule adaptadoresNaoSeConhecem = noClasses()
            .that().resideInAPackage(CLI)
            .should().dependOnClassesThat().resideInAPackage(ADAPTERS_OUT);

    @ArchTest
    static final ArchRule oDominioNaoConheceAsPortas = noClasses()
            .that().resideInAPackage(DOMAIN)
            .should().dependOnClassesThat().resideInAnyPackage(APPLICATION, PORTS_IN, PORTS_OUT, PLUGIN, DTO);

    @ArchTest
    static final ArchRule noCycles =
            slices().matching("br.com.unipds.cotuba.(*)..").should().beFreeOfCycles();
}
