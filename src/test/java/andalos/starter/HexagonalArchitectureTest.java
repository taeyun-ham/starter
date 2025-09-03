package andalos.starter;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.library.Architectures;

// ImportOption.OnlyIncludeTests.class => test 패키지에 있는 클래스는 검사하지 않는다.
@AnalyzeClasses(packages = "andalos.starter", importOptions = ImportOption.DoNotIncludeTests.class)
public class HexagonalArchitectureTest {
	@ArchTest
	void hexagonalArchitecture(JavaClasses classes) {
		Architectures.layeredArchitecture()
			.consideringAllDependencies()
			.layer("starter").definedBy("andalos.starter")
			.layer("domain").definedBy("andalos.starter.domain..")
			.layer("application").definedBy("andalos.starter.application..")
			.layer("adapter").definedBy("andalos.starter.adapter..")
			.whereLayer("domain").mayOnlyBeAccessedByLayers("application", "adapter")
			.whereLayer("application").mayOnlyBeAccessedByLayers("adapter")
			.whereLayer("adapter").mayOnlyBeAccessedByLayers("starter")
			// .whereLayer("adapter").mayNotBeAccessedByAnyLayer()
			.check(classes);

	}
}
