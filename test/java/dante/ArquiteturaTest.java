package dante;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** CT-06: regras de dependência entre camadas; falhas registram dívida arquitetural. */
class ArquiteturaTest {
    @Test void ct06_viewNaoPodeDependerDiretamenteDeDao() {
        ArchRule regra = noClasses().that().resideInAPackage("view.telas..")
            .should().dependOnClassesThat().resideInAPackage("dao..");
        regra.check(new ClassFileImporter().importPackages("view.telas", "dao"));
    }

    @Test void ct06_boNaoPodeDependerDeSwing() {
        ArchRule regra = noClasses().that().resideInAPackage("model.entidades..")
            .should().dependOnClassesThat().resideInAnyPackage("javax.swing..", "java.awt..", "java.sql..", "view.telas..");
        regra.check(new ClassFileImporter().importPackages("model.entidades", "view.telas"));
    }
}
