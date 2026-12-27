/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.lang.reflect.Method;
import java.util.List;

import org.springframework.util.Assert;

/**
 * An abstraction for resolving the constraints of a class's methods.
 * <p>
 * A method is identified by its name and the class that declares it, either directly or
 * by one of its supertypes. If the method is overloaded, its parameter types must also be
 * specified. A parameter is identified by its zero-based index or by its name.
 *
 * @author Dmytro Nosan
 * @since 4.2.0
 * @see MethodConstraintDescriptions
 */
public interface MethodConstraintResolver {

	/**
	 * Resolves and returns the constraints for the parameter at the given
	 * {@code parameterIndex} of the method with the given {@code methodName} and
	 * {@code parameterTypes} that is declared by the given {@code clazz} or one of its
	 * supertypes. If there are no constraints, an empty list is returned.
	 * @param parameterIndex the index of the parameter
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method
	 * @param clazz the class
	 * @return the list of constraints, never {@code null}
	 */
	List<Constraint> resolveForParameter(int parameterIndex, String methodName, Class<?>[] parameterTypes,
			Class<?> clazz);

	/**
	 * Resolves and returns the constraints for the parameter with the given
	 * {@code parameterName} of the method with the given {@code methodName} and
	 * {@code parameterTypes} that is declared by the given {@code clazz} or one of its
	 * supertypes. If there are no constraints, an empty list is returned.
	 * <p>
	 * The default implementation finds the index of the parameter with the given name and
	 * delegates to {@link #resolveForParameter(int, String, Class[], Class)}. It requires
	 * the method's parameter names to be available at runtime.
	 * @param parameterName the name of the parameter
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method
	 * @param clazz the class
	 * @return the list of constraints, never {@code null}
	 * @throws IllegalStateException if the method's parameter names are not available
	 */
	default List<Constraint> resolveForParameter(String parameterName, String methodName, Class<?>[] parameterTypes,
			Class<?> clazz) {
		Assert.notNull(parameterName, "'parameterName' must not be null");
		Assert.notNull(methodName, "'methodName' must not be null");
		Assert.notNull(parameterTypes, "'parameterTypes' must not be null");
		Assert.noNullElements(parameterTypes, "'parameterTypes' must not contain null elements");
		Assert.notNull(clazz, "'clazz' must not be null");
		Method method = MethodFinder.findMethod(clazz, methodName, parameterTypes);
		return resolveForParameter(MethodFinder.findParameterIndex(method, parameterName), methodName, parameterTypes,
				clazz);
	}

	/**
	 * Resolves and returns the constraints for the parameter at the given
	 * {@code parameterIndex} of the method with the given {@code methodName} that is
	 * declared by the given {@code clazz} or one of its supertypes. The method must not
	 * be overloaded. If there are no constraints, an empty list is returned.
	 * @param parameterIndex the index of the parameter
	 * @param methodName the name of the method
	 * @param clazz the class
	 * @return the list of constraints, never {@code null}
	 */
	default List<Constraint> resolveForParameter(int parameterIndex, String methodName, Class<?> clazz) {
		Assert.notNull(methodName, "'methodName' must not be null");
		Assert.notNull(clazz, "'clazz' must not be null");
		Method method = MethodFinder.findMethod(clazz, methodName);
		return resolveForParameter(parameterIndex, methodName, method.getParameterTypes(), clazz);
	}

	/**
	 * Resolves and returns the constraints for the parameter with the given
	 * {@code parameterName} of the method with the given {@code methodName} that is
	 * declared by the given {@code clazz} or one of its supertypes. The method must not
	 * be overloaded. If there are no constraints, an empty list is returned.
	 * @param parameterName the name of the parameter
	 * @param methodName the name of the method
	 * @param clazz the class
	 * @return the list of constraints, never {@code null}
	 * @throws IllegalStateException if the method's parameter names are not available
	 */
	default List<Constraint> resolveForParameter(String parameterName, String methodName, Class<?> clazz) {
		Assert.notNull(parameterName, "'parameterName' must not be null");
		Assert.notNull(methodName, "'methodName' must not be null");
		Assert.notNull(clazz, "'clazz' must not be null");
		Method method = MethodFinder.findMethod(clazz, methodName);
		return resolveForParameter(MethodFinder.findParameterIndex(method, parameterName), methodName,
				method.getParameterTypes(), clazz);
	}

}
