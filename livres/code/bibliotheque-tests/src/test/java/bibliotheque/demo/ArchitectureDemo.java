package bibliotheque.demo;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Une règle volontairement fausse : Calendrier utilise java.time. */
@AnalyzeClasses(packages = "bibliotheque", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureDemo {

    @ArchTest
    static final ArchRule lesOutilsSansJavaTime = noClasses()
            .that().resideInAPackage("..outils..")
            .should().dependOnClassesThat().resideInAPackage("java.time..");
}
