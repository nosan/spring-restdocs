/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;

import org.jspecify.annotations.Nullable;

import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodIntrospector;
import org.springframework.util.Assert;

/**
 * Finds the methods, and the indexes of their parameters, that a
 * {@link MethodConstraintResolver} resolves constraints for.
 * <p>
 * The methods of a class are the methods declared by the class and by its superclasses
 * and interfaces. A method that overrides another, including one that overrides a generic
 * method, is the same method as the method that it overrides. Static methods are ignored
 * as Bean Validation ignores them, as are the methods declared by {@link Object}.
 *
 * @author Dmytro Nosan
 */
final class MethodFinder {

	private MethodFinder() {
	}

	/**
	 * Finds the only method of the given {@code clazz} with the given {@code methodName}.
	 * @param clazz the class
	 * @param methodName the name of the method
	 * @return the method
	 * @throws IllegalArgumentException if there is no such method or more than one
	 */
	static Method findMethod(Class<?> clazz, String methodName) {
		List<Method> methods = findMethods(clazz, methodName);
		Assert.isTrue(!methods.isEmpty(), () -> "No method '" + methodName + "' found on " + clazz.getName());
		Assert.isTrue(methods.size() == 1, () -> "Found " + methods.size() + " methods named '" + methodName + "' on "
				+ clazz.getName() + ": " + signatures(methods) + ". Specify the parameter types of the one to use");
		return methods.get(0);
	}

	/**
	 * Finds the method of the given {@code clazz} with the given {@code methodName} and
	 * {@code parameterTypes}.
	 * @param clazz the class
	 * @param methodName the name of the method
	 * @param parameterTypes the parameter types of the method
	 * @return the method
	 * @throws IllegalArgumentException if there is no such method
	 */
	static Method findMethod(Class<?> clazz, String methodName, Class<?>[] parameterTypes) {
		for (Method method : findMethods(clazz, methodName)) {
			if (Arrays.equals(method.getParameterTypes(), parameterTypes)) {
				return method;
			}
		}
		throw new IllegalArgumentException("No method '" + methodName + "' with parameter types "
				+ Arrays.toString(parameterTypes) + " found on " + clazz.getName());
	}

	/**
	 * Finds the index of the given {@code method}'s parameter with the given
	 * {@code parameterName}.
	 * @param method the method
	 * @param parameterName the name of the parameter
	 * @return the index of the parameter
	 * @throws IllegalArgumentException if there is no such parameter
	 * @throws IllegalStateException if the method's parameter names are not available
	 */
	static int findParameterIndex(Method method, String parameterName) {
		@Nullable String[] parameterNames = DefaultParameterNameDiscoverer.getSharedInstance().getParameterNames(method);
		if (parameterNames == null) {
			throw new IllegalStateException("Parameter names of method '" + method.getName()
					+ "' are not available. Compile with '-parameters' or use the parameter's index");
		}
		for (int i = 0; i < parameterNames.length; i++) {
			if (parameterName.equals(parameterNames[i])) {
				return i;
			}
		}
		throw new IllegalArgumentException("No parameter '" + parameterName + "' found on method '" + method.getName()
				+ "' with parameter types " + Arrays.toString(method.getParameterTypes()));
	}

	private static List<Method> findMethods(Class<?> clazz, String methodName) {
		List<Method> methods = new ArrayList<>();
		for (Method method : MethodIntrospector.selectMethods(clazz, MethodFinder::isInstanceMethod)) {
			if (method.getName().equals(methodName)) {
				methods.add(method);
			}
		}
		return methods;
	}

	private static boolean isInstanceMethod(Method method) {
		return !Modifier.isStatic(method.getModifiers());
	}

	private static List<String> signatures(List<Method> methods) {
		List<String> signatures = new ArrayList<>();
		for (Method method : methods) {
			StringJoiner signature = new StringJoiner(", ", method.getName() + "(", ")");
			for (Class<?> parameterType : method.getParameterTypes()) {
				signature.add(parameterType.getTypeName());
			}
			signatures.add(signature.toString());
		}
		Collections.sort(signatures);
		return signatures;
	}

}
