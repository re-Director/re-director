package de.jensknipper.redirector;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.checks.*;
import com.enofex.taikai.core.ClassCriteria;
import com.enofex.taikai.java.ImportPatterns;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.slf4j.Logger;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import static com.tngtech.archunit.core.domain.JavaModifier.FINAL;
import static com.tngtech.archunit.core.domain.JavaModifier.PRIVATE;

class ArchitectureTest {

  @DisplayName("Should fulfill architecture constraints")
  @TestFactory
  Stream<DynamicTest> architecture() {
    return Taikai.builder()
        .namespace("de.jensknipper.redirector")
        .excludeClasses("de.jensknipper.redirector.database..")
        // .failOnEmpty(true) no utility class
        .java(java ->
            java.classesShouldBeNullMarked()
                .classesShouldImplementHashCodeAndEquals()
                .classesShouldResideInPackage("de.jensknipper.redirector..")
                .fieldsShouldNotBePublic()
                .finalClassesShouldNotHaveProtectedMembers()
                .imports(imports ->
                    imports
                        .shouldHaveNoCycles()
                        .shouldNotImport(ImportPatterns.lombok())
                        .shouldNotImport(ImportPatterns.hamcrest())
                        .shouldNotImport(ImportPatterns.shaded())
                        .shouldNotImport(ClassCriteria.inPackage("org.jetbrains.annotations..")))
                .naming(naming ->
                    naming
                        .classesShouldNotMatch(".*Impl")
                        .constantsShouldFollowConventions()
                        .enumConstantsShouldFollowConventions()
                        .fieldsShouldNotMatch(".*(List|Set|Map)$")
                        .interfacesShouldNotHavePrefixI()
                        .packagesShouldMatchDefault())
                .noUsageOf(Calendar.class)
                .noUsageOf(Date.class)
                .noUsageOf(SimpleDateFormat.class)
                .noUsageOfDeprecatedAPIs()
                .noUsageOfSystemOutOrErr()
                .methodsShouldNotDeclareGenericExceptions()
                .utilityClassesShouldBeFinalAndHavePrivateConstructor()
                .serialVersionUIDFieldsShouldBeStaticFinalLong())
        .logging(logging ->
            logging.loggersShouldFollowConventions(Logger.class, "LOG", List.of(PRIVATE, FINAL)))
        .metrics(metrics ->
            metrics
                .classesShouldNotExceedMaxInheritanceDepth(2)
                .packagesShouldNotExceedMaxClasses(20)
                .classesShouldNotExceedMaxDependencies(25))
        .spring(spring ->
            spring
                .boot(boot -> boot.applicationClassShouldResideInPackage())
                .configurations(
                    configurations -> configurations.namesShouldMatch(".*(Config|Configuration)"))
                .controllers(controllers ->
                    controllers
                        .namesShouldEndWithController()
                        .shouldBePackagePrivate()
                        .shouldNotDependOnOtherControllers()
                        .shouldNotDependOnRepositories()
                        .shouldBeAnnotatedWithValidated()
                        .requestBodiesShouldBeValidated())
                .noAutowiredFields()
                .noInjectionIntoStaticFields()
                .noSelfInvocationOfProxiedMethods()
                .properties(properties ->
                    properties
                        .namesShouldEndWithProperties()
                        .shouldBeAnnotatedWithConfigurationProperties()
                        .shouldBeRecords())
                .repositories(repositories ->
                    repositories
                        .namesShouldEndWithRepository()
                        .shouldBeAnnotatedWithRepository()
                        .shouldNotDependOnServices()
                        .shouldNotDependOnControllers())
                .services(services ->
                    services
                        .namesShouldEndWithService()
                        .shouldBeAnnotatedWithService()
                        .shouldNotDependOnControllers())
                .transactional(transactional ->
                    transactional
                        .methodsShouldBePublic()
                        .shouldNotBeSelfInvoked()
                        .shouldNotBeUsedInControllers()))
        .test(test ->
            test.junit(junit ->
                junit
                    .classesShouldMatch(".*(Test|IT)")
                    .classesShouldBePackagePrivate(ClassCriteria.nameMatching(".*(Test|IT)"))
                    .classesShouldNotBeAnnotatedWithDisabled()
                    .methodsShouldBePackagePrivate()
                    .methodsShouldContainAssertionsOrVerifications()
                    .methodsShouldNotBeAnnotatedWithDisabled()
                    .nestedClassesShouldBeAnnotatedWithNested()
                    .testsShouldBeExecutable()))
        .discoverChecks(checks ->
            checks
                .configure(
                    RequiredFilesCheck.class,
                    RequiredFilesCheck.files(
                        "README.md",
                        "LICENSE",
                        "CONTRIBUTING.md",
                        "SECURITY.md"))
                .configure(MavenWrapperCheck.class, MavenWrapperCheck.directories("."))
                .configure(
                    ForbiddenFilesCheck.class,
                    ForbiddenFilesCheck.files(
                        "src/main/**/*.pem",
                        "src/main/**/*.key",
                        "src/main/**/*.p12",
                        "src/main/**/*.jks",
                        "src/main/**/.env",
                        "src/main/**/*.class",
                        "src/main/**/*.jar"))
                .configure(
                    FileContentCheck.class,
                    FileContentCheck.rules(
                        // FileContentCheck.forbid("src/main/**/*.java", "^import .*\\*;"), adjust formatter - no star imports
                        FileContentCheck.require(
                            "src/main/**/package-info.java",
                            "^@org\\.jspecify\\.annotations\\.NullMarked$")))
                .configure(ClassFileVersionCheck.class, ClassFileVersionCheck.javaVersion(27)))
        .build()
        .dynamicTests();
  }
}
