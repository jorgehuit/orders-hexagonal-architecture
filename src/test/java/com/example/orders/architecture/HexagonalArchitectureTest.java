package com.example.orders.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * The architecture rules written as tests.
 * If someone imports Spring or JPA into the domain, the build fails.
 */
@AnalyzeClasses(packages = "com.example.orders", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String DOMAIN = "com.example.orders.domain..";
    private static final String APPLICATION = "com.example.orders.application..";
    private static final String INFRA = "com.example.orders.infra..";

    @ArchTest
    static final ArchRule domain_and_application_do_not_know_frameworks =
            noClasses().that().resideInAnyPackage(DOMAIN, APPLICATION)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "jakarta.validation..",
                            "tools.jackson..",
                            "com.fasterxml.jackson..",
                            "org.hibernate..")
                    .because("the core of the hexagon must be plain Java");

    @ArchTest
    static final ArchRule domain_does_not_know_other_layers =
            noClasses().that().resideInAPackage(DOMAIN)
                    .should().dependOnClassesThat().resideInAnyPackage(APPLICATION, INFRA);

    @ArchTest
    static final ArchRule application_does_not_know_infrastructure =
            noClasses().that().resideInAPackage(APPLICATION)
                    .should().dependOnClassesThat().resideInAPackage(INFRA);

    @ArchTest
    static final ArchRule layers =
            layeredArchitecture().consideringOnlyDependenciesInLayers()
                    .layer("Domain").definedBy(DOMAIN)
                    .layer("Application").definedBy(APPLICATION)
                    .layer("Infrastructure").definedBy(INFRA)
                    .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
                    .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
                    .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure");

    @ArchTest
    static final ArchRule adapters_do_not_know_each_other =
            noClasses().that().resideInAPackage("..infra.rest..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infra.jpa..", "..infra.memory..");
}
