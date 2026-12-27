/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.util.Assert;

/**
 * Provides access to descriptions of the constraints on a method's parameters. The method
 * may be declared by the class or by one of its supertypes. Its parameter types only need
 * to be specified if the method is overloaded.
 *
 * @author Dmytro Nosan
 * @since 4.2.0
 */
public final class MethodConstraintDescriptions {

	private final Class<?> clazz;

	private final String methodName;

	private final Class<?>[] parameterTypes;

	private final MethodConstraintResolver constraintResolver;

	private final ConstraintDescriptionResolver descriptionResolver;

	/**
	 * Create a new {@code MethodConstraintDescriptions} for the method of the given
	 * {@code clazz} with the given {@code methodName} and {@code parameterTypes}.
	 * Constraints will be resolved using a {@link ValidatorConstraintResolver} and
	 * descriptions will be resolved using a
	 * {@link ResourceBundleConstraintDescriptionResolver}.
	 * @param clazz the class
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method, only required if the
	 * method is overloaded
	 */
	public MethodConstraintDescriptions(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
		this(clazz, new ValidatorConstraintResolver(), new ResourceBundleConstraintDescriptionResolver(), methodName,
				parameterTypes);
	}

	/**
	 * Create a new {@code MethodConstraintDescriptions} for the method of the given
	 * {@code clazz} with the given {@code methodName} and {@code parameterTypes}.
	 * Constraints will be resolved using the given {@code constraintResolver} and
	 * descriptions will be resolved using a
	 * {@link ResourceBundleConstraintDescriptionResolver}.
	 * @param clazz the class
	 * @param constraintResolver the constraint resolver
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method, only required if the
	 * method is overloaded
	 */
	public MethodConstraintDescriptions(Class<?> clazz, MethodConstraintResolver constraintResolver, String methodName,
			Class<?>... parameterTypes) {
		this(clazz, constraintResolver, new ResourceBundleConstraintDescriptionResolver(), methodName, parameterTypes);
	}

	/**
	 * Create a new {@code MethodConstraintDescriptions} for the method of the given
	 * {@code clazz} with the given {@code methodName} and {@code parameterTypes}.
	 * Constraints will be resolved using a {@link ValidatorConstraintResolver} and
	 * descriptions will be resolved using the given {@code descriptionResolver}.
	 * @param clazz the class
	 * @param descriptionResolver the description resolver
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method, only required if the
	 * method is overloaded
	 */
	public MethodConstraintDescriptions(Class<?> clazz, ConstraintDescriptionResolver descriptionResolver,
			String methodName, Class<?>... parameterTypes) {
		this(clazz, new ValidatorConstraintResolver(), descriptionResolver, methodName, parameterTypes);
	}

	/**
	 * Create a new {@code MethodConstraintDescriptions} for the method of the given
	 * {@code clazz} with the given {@code methodName} and {@code parameterTypes}.
	 * Constraints will be resolved using the given {@code constraintResolver} and
	 * descriptions will be resolved using the given {@code descriptionResolver}.
	 * @param clazz the class
	 * @param constraintResolver the constraint resolver
	 * @param descriptionResolver the description resolver
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method, only required if the
	 * method is overloaded
	 */
	public MethodConstraintDescriptions(Class<?> clazz, MethodConstraintResolver constraintResolver,
			ConstraintDescriptionResolver descriptionResolver, String methodName, Class<?>... parameterTypes) {
		Assert.notNull(clazz, "'clazz' must not be null");
		Assert.notNull(constraintResolver, "'constraintResolver' must not be null");
		Assert.notNull(descriptionResolver, "'descriptionResolver' must not be null");
		Assert.notNull(methodName, "'methodName' must not be null");
		Assert.notNull(parameterTypes, "'parameterTypes' must not be null");
		Assert.noNullElements(parameterTypes, "'parameterTypes' must not contain null elements");
		this.clazz = clazz;
		this.methodName = methodName;
		this.parameterTypes = parameterTypes.clone();
		this.constraintResolver = constraintResolver;
		this.descriptionResolver = descriptionResolver;
	}

	/**
	 * Returns a list of the descriptions for the constraints on the method's parameter at
	 * the given {@code parameterIndex}.
	 * @param parameterIndex the index of the parameter
	 * @return the list of constraint descriptions
	 * @see MethodConstraintResolver#resolveForParameter(int, String, Class)
	 * @see MethodConstraintResolver#resolveForParameter(int, String, Class[], Class)
	 */
	public List<String> descriptionsForParameter(int parameterIndex) {
		if (this.parameterTypes.length > 0) {
			return describe(this.constraintResolver.resolveForParameter(parameterIndex, this.methodName,
					this.parameterTypes, this.clazz));
		}
		return describe(this.constraintResolver.resolveForParameter(parameterIndex, this.methodName, this.clazz));
	}

	/**
	 * Returns a list of the descriptions for the constraints on the method's parameter
	 * with the given {@code parameterName}. The name is the parameter's name in the
	 * method's declaration.
	 * @param parameterName the name of the parameter
	 * @return the list of constraint descriptions
	 * @see MethodConstraintResolver#resolveForParameter(String, String, Class)
	 * @see MethodConstraintResolver#resolveForParameter(String, String, Class[], Class)
	 */
	public List<String> descriptionsForParameter(String parameterName) {
		Assert.notNull(parameterName, "'parameterName' must not be null");
		if (this.parameterTypes.length > 0) {
			return describe(this.constraintResolver.resolveForParameter(parameterName, this.methodName,
					this.parameterTypes, this.clazz));
		}
		return describe(this.constraintResolver.resolveForParameter(parameterName, this.methodName, this.clazz));
	}

	private List<String> describe(List<Constraint> constraints) {
		List<String> descriptions = new ArrayList<>();
		for (Constraint constraint : constraints) {
			descriptions.add(this.descriptionResolver.resolveDescription(constraint));
		}
		Collections.sort(descriptions);
		return descriptions;
	}

}
