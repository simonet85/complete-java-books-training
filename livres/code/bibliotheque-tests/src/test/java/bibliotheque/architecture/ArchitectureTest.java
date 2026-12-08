package bibliotheque.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "bibliotheque", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule leDomaineResteIndependant = classes()
            .that().resideInAPackage("..domaine..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..domaine..", "..validation..", "..outils..");

    @ArchTest
    static final ArchRule leDepotNeConnaitQueLeDomaine = classes()
            .that().resideInAPackage("..depot..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..domaine..");

    @ArchTest
    static final ArchRule lesOutilsSontAutonomes = classes()
            .that().resideInAPackage("..outils..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..");

    @ArchTest
    static final ArchRule laValidationEstAutonome = classes()
            .that().resideInAPackage("..validation..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..validation..");

    @ArchTest
    static final ArchRule leServiceAssembleLesCouches = classes()
            .that().resideInAPackage("..service..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "..domaine..", "..depot..", "..outils..",
                    "..validation..", "..service..");

    @ArchTest
    static final ArchRule leContratResteUnAdaptateur = classes()
            .that().resideInAPackage("..contrat..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "com.sun.net.httpserver..",
                    "com.fasterxml.jackson..", "..contrat..");

    @ArchTest
    static final ArchRule jacksonNeFuitPasHorsDuContrat = noClasses()
            .that().resideOutsideOfPackage("..contrat..")
            .should().dependOnClassesThat().resideInAPackage("com.fasterxml.jackson..");

    @ArchTest
    static final ArchRule aucunCadreDePersistanceDansLeCoeur = noClasses()
            .should().dependOnClassesThat()
            .resideInAnyPackage("jakarta.persistence..", "org.springframework..", "java.sql..");

    @ArchTest
    static final ArchRule pasDeCycleEntrePaquets = com.tngtech.archunit.library.dependencies.SlicesRuleDefinition
            .slices().matching("bibliotheque.(*)..").should().beFreeOfCycles();
}
