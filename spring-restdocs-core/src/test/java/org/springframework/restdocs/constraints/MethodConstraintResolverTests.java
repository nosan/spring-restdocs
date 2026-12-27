/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link MethodConstraintResolver}.
 *
 * @author Dmytro Nosan
 */
class MethodConstraintResolverTests {

	private final MethodConstraintResolver resolver = (parameterIndex, methodName, parameterTypes,
			clazz) -> List.of(new Constraint(
					Arrays.stream(parameterTypes)
						.map(Class::getSimpleName)
						.collect(Collectors.joining(", ", methodName + "(", ")[" + parameterIndex + "]")),
					Collections.emptyMap()));

	@Test
	void resolveForParameterByNameDelegatesWithIndex() {
		assertThat(this.resolver.resolveForParameter("baz", "foo", new Class<?>[] { String.class, int.class },
				Methods.class))
			.extracting(Constraint::getName)
			.containsExactly("foo(String, int)[1]");
	}

	@Test
	void resolveForParameterWithoutParameterTypesDelegatesWithParameterTypes() {
		assertThat(this.resolver.resolveForParameter(1, "foo", Methods.class)).extracting(Constraint::getName)
			.containsExactly("foo(String, int)[1]");
	}

	@Test
	void resolveForParameterByNameWithoutParameterTypesDelegatesWithParameterTypesAndIndex() {
		assertThat(this.resolver.resolveForParameter("baz", "foo", Methods.class)).extracting(Constraint::getName)
			.containsExactly("foo(String, int)[1]");
	}

	static class Methods {

		void foo(String bar, int baz) {
		}

	}

}
