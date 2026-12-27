/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.metadata.BeanDescriptor;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.validation.metadata.ElementDescriptor;
import jakarta.validation.metadata.MethodDescriptor;
import org.jspecify.annotations.Nullable;

import org.springframework.util.Assert;

/**
 * A {@link ConstraintResolver} and {@link MethodConstraintResolver} that uses a Bean
 * Validation {@link Validator} to resolve constraints. The name of the constraint is the
 * fully-qualified class name of the constraint annotation. For example, a {@link NotNull}
 * constraint will be named {@code jakarta.validation.constraints.NotNull}.
 * <p>
 * Constraints can be resolved for a property or for a method parameter. By default, all
 * of an element's constraints are resolved, irrespective of their validation groups. Use
 * {@link #withConstraints(ValidatorConstraintLookup)} to control which constraints are
 * resolved, for example with {@link ValidatorConstraintLookup#inGroups} to resolve only
 * the constraints in particular validation groups.
 *
 * @author Andy Wilkinson
 *
 */
public class ValidatorConstraintResolver implements ConstraintResolver, MethodConstraintResolver {

	private final Validator validator;

	private final ValidatorConstraintLookup lookup;

	/**
	 * Creates a new {@code ValidatorConstraintResolver} that will use a {@link Validator}
	 * in its default configuration to resolve constraints.
	 *
	 * @see Validation#buildDefaultValidatorFactory()
	 * @see ValidatorFactory#getValidator()
	 */
	public ValidatorConstraintResolver() {
		this(Validation.buildDefaultValidatorFactory().getValidator());
	}

	/**
	 * Creates a new {@code ValidatorConstraintResolver} that will use the given
	 * {@code Validator} to resolve constraints.
	 * @param validator the validator
	 */
	public ValidatorConstraintResolver(Validator validator) {
		this(validator, ValidatorConstraintLookup.all());
	}

	private ValidatorConstraintResolver(Validator validator, ValidatorConstraintLookup lookup) {
		this.validator = validator;
		this.lookup = lookup;
	}

	/**
	 * Returns a new {@code ValidatorConstraintResolver} that uses the same
	 * {@link Validator} as this resolver and the given {@link ValidatorConstraintLookup}
	 * to find an element's constraints. The lookup replaces any lookup that this resolver
	 * was configured with.
	 * @param lookup the constraint lookup
	 * @return the new resolver
	 * @since 4.2.0
	 * @see ValidatorConstraintLookup#all()
	 * @see ValidatorConstraintLookup#inGroups(Class...)
	 */
	public ValidatorConstraintResolver withConstraints(ValidatorConstraintLookup lookup) {
		Assert.notNull(lookup, "'lookup' must not be null");
		return new ValidatorConstraintResolver(this.validator, lookup);
	}

	@Override
	public List<Constraint> resolveForProperty(String property, Class<?> clazz) {
		BeanDescriptor beanDescriptor = this.validator.getConstraintsForClass(clazz);
		return resolve(beanDescriptor.getConstraintsForProperty(property));
	}

	/**
	 * Resolves and returns the constraints for the parameter at the given
	 * {@code parameterIndex} of the method with the given {@code methodName} and
	 * {@code parameterTypes} that is declared by the given {@code clazz} or one of its
	 * supertypes. If the parameter has no constraints, or there is no such method, an
	 * empty list is returned.
	 * @param parameterIndex the index of the parameter
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method
	 * @param clazz the class
	 * @return the list of constraints, never {@code null}
	 * @since 4.2.0
	 * @see BeanDescriptor#getConstraintsForMethod(String, Class...)
	 */
	@Override
	public List<Constraint> resolveForParameter(int parameterIndex, String methodName, Class<?>[] parameterTypes,
			Class<?> clazz) {
		Assert.notNull(methodName, "'methodName' must not be null");
		Assert.notNull(parameterTypes, "'parameterTypes' must not be null");
		Assert.noNullElements(parameterTypes, "'parameterTypes' must not contain null elements");
		Assert.notNull(clazz, "'clazz' must not be null");
		Assert.isTrue(parameterIndex >= 0 && parameterIndex < parameterTypes.length,
				() -> "'parameterIndex' " + parameterIndex + " is out of range for method '" + methodName + "' with "
						+ parameterTypes.length + " parameter(s)");
		BeanDescriptor beanDescriptor = this.validator.getConstraintsForClass(clazz);
		MethodDescriptor methodDescriptor = beanDescriptor.getConstraintsForMethod(methodName, parameterTypes);
		return resolve(
				(methodDescriptor != null) ? methodDescriptor.getParameterDescriptors().get(parameterIndex) : null);
	}

	private List<Constraint> resolve(@Nullable ElementDescriptor descriptor) {
		List<Constraint> constraints = new ArrayList<>();
		if (descriptor != null) {
			for (ConstraintDescriptor<?> constraintDescriptor : this.lookup.lookup(descriptor)) {
				constraints.add(new Constraint(constraintDescriptor.getAnnotation().annotationType().getName(),
						constraintDescriptor.getAttributes()));
			}
		}
		return constraints;
	}

}
