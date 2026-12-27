/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link MethodConstraintDescriptions}.
 *
 * @author Dmytro Nosan
 */
class MethodConstraintDescriptionsTests {

	private final MethodConstraintResolver constraintResolver = mock(MethodConstraintResolver.class);

	private final ConstraintDescriptionResolver constraintDescriptionResolver = mock(
			ConstraintDescriptionResolver.class);

	private final Constraint constraint1 = new Constraint("constraint1", Collections.emptyMap());

	private final Constraint constraint2 = new Constraint("constraint2", Collections.emptyMap());

	@Test
	void descriptionsForParameter() {
		given(this.constraintResolver.resolveForParameter(1, "foo", new Class<?>[] { String.class, int.class },
				Constrained.class))
			.willReturn(Arrays.asList(this.constraint1, this.constraint2));
		givenDescriptions();
		assertThat(descriptions("foo", String.class, int.class).descriptionsForParameter(1)).containsExactly("Alpha",
				"Bravo");
	}

	@Test
	void descriptionsForParameterByName() {
		given(this.constraintResolver.resolveForParameter("baz", "foo", new Class<?>[] { String.class, int.class },
				Constrained.class))
			.willReturn(Arrays.asList(this.constraint1, this.constraint2));
		givenDescriptions();
		assertThat(descriptions("foo", String.class, int.class).descriptionsForParameter("baz"))
			.containsExactly("Alpha", "Bravo");
	}

	@Test
	void descriptionsForParameterWithoutParameterTypes() {
		given(this.constraintResolver.resolveForParameter(1, "foo", Constrained.class))
			.willReturn(Arrays.asList(this.constraint1, this.constraint2));
		givenDescriptions();
		assertThat(descriptions("foo").descriptionsForParameter(1)).containsExactly("Alpha", "Bravo");
	}

	@Test
	void descriptionsForParameterByNameWithoutParameterTypes() {
		given(this.constraintResolver.resolveForParameter("baz", "foo", Constrained.class))
			.willReturn(Arrays.asList(this.constraint1, this.constraint2));
		givenDescriptions();
		assertThat(descriptions("foo").descriptionsForParameter("baz")).containsExactly("Alpha", "Bravo");
	}

	@Test
	void emptyListOfDescriptionsWhenThereAreNoConstraints() {
		given(this.constraintResolver.resolveForParameter(0, "foo", new Class<?>[] { String.class, int.class },
				Constrained.class))
			.willReturn(Collections.emptyList());
		assertThat(descriptions("foo", String.class, int.class).descriptionsForParameter(0)).isEmpty();
	}

	@Test
	void parameterTypesAreCopied() {
		Class<?>[] parameterTypes = { String.class, int.class };
		MethodConstraintDescriptions descriptions = descriptions("foo", parameterTypes);
		parameterTypes[0] = Object.class;
		descriptions.descriptionsForParameter(0);
		then(this.constraintResolver).should()
			.resolveForParameter(0, "foo", new Class<?>[] { String.class, int.class }, Constrained.class);
	}

	private void givenDescriptions() {
		given(this.constraintDescriptionResolver.resolveDescription(this.constraint1)).willReturn("Bravo");
		given(this.constraintDescriptionResolver.resolveDescription(this.constraint2)).willReturn("Alpha");
	}

	private MethodConstraintDescriptions descriptions(String methodName, Class<?>... parameterTypes) {
		return new MethodConstraintDescriptions(Constrained.class, this.constraintResolver,
				this.constraintDescriptionResolver, methodName, parameterTypes);
	}

	static class Constrained {

	}

}
