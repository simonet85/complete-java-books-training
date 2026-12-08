package fr.exemple.bibliotheque;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "fr.exemple.bibliotheque", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule le_domaine_ignore_la_technique =
            noClasses().that().resideInAPackage("..domaine..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..application..", "..adaptateurs..", "..configuration..");

    @ArchTest
    static final ArchRule l_application_ignore_les_adaptateurs =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..adaptateurs..", "..configuration..");

    @ArchTest
    static final ArchRule les_adaptateurs_ignorent_l_assemblage =
            noClasses().that().resideInAPackage("..adaptateurs..")
                    .should().dependOnClassesThat().resideInAPackage("..configuration..");

    @ArchTest
    static final ArchRule les_paquets_ne_forment_pas_de_cycle =
            slices().matching("fr.exemple.bibliotheque.(*)..").should().beFreeOfCycles();
}
