/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.docs.documentingyourapi.constraints.methodparameters;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;

import org.springframework.restdocs.constraints.MethodConstraintDescriptions;

import static org.assertj.core.api.Assertions.assertThat;

public class MethodParameterConstraints {

	@Test
	void test() {
		MethodConstraintDescriptions searchConstraints = new MethodConstraintDescriptions(UserController.class,
				"search"); // <1>
		List<String> descriptions = searchConstraints.descriptionsForParameter("limit"); // <2>
		assertThat(descriptions).containsExactly("Must be at least 1", "Must be at most 100");
	}

	static class UserController {

		void search(@NotBlank String name, @Min(1) @Max(100) int limit) {
		}

	}

}
