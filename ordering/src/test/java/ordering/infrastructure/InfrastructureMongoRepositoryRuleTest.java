package ordering.infrastructure;



import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;

@AnalyzeClasses(packages = "ordering")
public class InfrastructureMongoRepositoryRuleTest {

    @Test
    void only_infrastructure_classes_should_implement_spring_data_repositories() {
        var importedClasses = new ClassFileImporter().importPackages("ordering");

        var rule = ArchRuleDefinition.classes()
                .that().areAssignableTo(Repository.class)
                .should().resideInAPackage("..infrastructure.repository..");

        rule.check(importedClasses);
    }

    @Test
    void domain_and_application_should_not_depend_on_spring_data_repository() {
        var importedClasses = new ClassFileImporter().importPackages("ordering");

        var rule = ArchRuleDefinition.noClasses()
                .that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework.data.repository");

        rule.check(importedClasses);
    }

    @Test
    void infrastructure_should_wrap_spring_data_repository_via_adapter() {
        var rule = ArchRuleDefinition.classes()
                .that().implement(Repository.class)
                .should().onlyBeAccessed().byClassesThat()
                .resideInAnyPackage("..infrastructure.persistence..", "..infrastructure.service..");

        var importedClasses = new ClassFileImporter().importPackages("ordering");
        rule.check(importedClasses);
    }
}
