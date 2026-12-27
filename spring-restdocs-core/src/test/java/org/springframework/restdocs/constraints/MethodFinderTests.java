/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link MethodFinder}.
 * <p>
 * The tests verify that a method is found as the Jakarta Bean Validation specification
 * describes the methods of a class:
 * <ul>
 * <li>Methods of super types are considered, so methods declared by the class, its
 * superclasses, and its interfaces are found (section 7.3, {@code BeanDescriptor}).</li>
 * <li>A method that overrides or implements another method, including a generic method,
 * is the same method, as constraints are declared once in a hierarchy and are inherited
 * by overriding and implementing methods (section 5.6.5).</li>
 * <li>Static methods are ignored, as they are ignored by validation (section 5.6.1).</li>
 * <li>Method visibility is not restricted (section 5.6.1).</li>
 * </ul>
 *
 * @author Dmytro Nosan
 */
class MethodFinderTests {

	@Test
	void findMethod() throws Exception {
		assertThat(MethodFinder.findMethod(Methods.class, "foo"))
			.isEqualTo(Methods.class.getDeclaredMethod("foo", String.class, int.class));
	}

	@Test
	void findMethodOfInheritedMethod() throws Exception {
		assertThat(MethodFinder.findMethod(ExtendedMethods.class, "foo"))
			.isEqualTo(Methods.class.getDeclaredMethod("foo", String.class, int.class));
	}

	@Test
	void findMethodOfOverloadedMethodIsRejected() {
		assertThatIllegalArgumentException().isThrownBy(() -> MethodFinder.findMethod(Methods.class, "bar"))
			.withMessage("Found 2 methods named 'bar' on " + Methods.class.getName()
					+ ": [bar(java.lang.String), bar(long)]. Specify the parameter types of the one to use");
	}

	@Test
	void findMethodOfUnknownMethodIsRejected() {
		assertThatIllegalArgumentException().isThrownBy(() -> MethodFinder.findMethod(Methods.class, "baz"))
			.withMessage("No method 'baz' found on " + Methods.class.getName());
	}

	@Test
	void findMethodOfGenericOverride() throws Exception {
		assertThat(MethodFinder.findMethod(GenericChild.class, "save"))
			.isEqualTo(GenericChild.class.getDeclaredMethod("save", String.class));
	}

	@Test
	void findMethodIgnoresStaticMethods() throws Exception {
		assertThat(MethodFinder.findMethod(StaticMethods.class, "find"))
			.isEqualTo(StaticMethods.class.getDeclaredMethod("find", int.class));
		assertThatIllegalArgumentException().isThrownBy(() -> MethodFinder.findMethod(StaticMethods.class, "only"))
			.withMessage("No method 'only' found on " + StaticMethods.class.getName());
	}

	@Test
	void findMethodIgnoresObjectMethods() {
		assertThatIllegalArgumentException().isThrownBy(() -> MethodFinder.findMethod(Methods.class, "toString"))
			.withMessage("No method 'toString' found on " + Methods.class.getName());
	}

	@Test
	void findMethodOfInterface() throws Exception {
		assertThat(MethodFinder.findMethod(Api.class, "get")).isEqualTo(Api.class.getDeclaredMethod("get", int.class));
	}

	@Test
	void findMethodOfUnimplementedInterfaceMethod() throws Exception {
		assertThat(MethodFinder.findMethod(AbstractApi.class, "get"))
			.isEqualTo(Api.class.getDeclaredMethod("get", int.class));
	}

	@Test
	void findMethodOfInterfaceMethodImplementedBySuperclass() throws Exception {
		assertThat(MethodFinder.findMethod(InheritedApi.class, "get"))
			.isEqualTo(ApiBase.class.getDeclaredMethod("get", int.class));
	}

	@Test
	void findMethodOfMethodDeclaredByUnrelatedInterfaces() {
		assertThat(MethodFinder.findMethod(TwoApis.class, "get").getParameterTypes()).containsExactly(int.class);
	}

	@Test
	void findMethodWithParameterTypes() throws Exception {
		assertThat(MethodFinder.findMethod(Methods.class, "bar", new Class<?>[] { long.class }))
			.isEqualTo(Methods.class.getDeclaredMethod("bar", long.class));
	}

	@Test
	void findMethodWithParameterTypesOfInheritedMethod() throws Exception {
		assertThat(MethodFinder.findMethod(ExtendedMethods.class, "foo", new Class<?>[] { String.class, int.class }))
			.isEqualTo(Methods.class.getDeclaredMethod("foo", String.class, int.class));
	}

	@Test
	void findMethodWithParameterTypesOfGenericOverride() throws Exception {
		assertThat(MethodFinder.findMethod(GenericChild.class, "save", new Class<?>[] { String.class }))
			.isEqualTo(GenericChild.class.getDeclaredMethod("save", String.class));
	}

	@Test
	void findMethodWithParameterTypesIgnoresStaticMethods() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> MethodFinder.findMethod(StaticMethods.class, "find", new Class<?>[] { String.class }))
			.withMessage("No method 'find' with parameter types [class java.lang.String] found on "
					+ StaticMethods.class.getName());
	}

	@Test
	void findMethodWithParameterTypesOfUnknownMethodIsRejected() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> MethodFinder.findMethod(Methods.class, "foo", new Class<?>[] { String.class }))
			.withMessage("No method 'foo' with parameter types [class java.lang.String] found on "
					+ Methods.class.getName());
	}

	@Test
	void findParameterIndex() throws Exception {
		Method method = Methods.class.getDeclaredMethod("foo", String.class, int.class);
		assertThat(MethodFinder.findParameterIndex(method, "bar")).isZero();
		assertThat(MethodFinder.findParameterIndex(method, "baz")).isOne();
	}

	@Test
	void findParameterIndexOfUnknownParameterIsRejected() throws Exception {
		Method method = Methods.class.getDeclaredMethod("foo", String.class, int.class);
		assertThatIllegalArgumentException().isThrownBy(() -> MethodFinder.findParameterIndex(method, "qux"))
			.withMessage("No parameter 'qux' found on method 'foo' with parameter types [class java.lang.String, int]");
	}

	@Test
	void findParameterIndexWithoutParameterNamesIsRejected() throws Exception {
		Method method = Comparable.class.getDeclaredMethod("compareTo", Object.class);
		assertThatIllegalStateException().isThrownBy(() -> MethodFinder.findParameterIndex(method, "o"))
			.withMessage("Parameter names of method 'compareTo' are not available. "
					+ "Compile with '-parameters' or use the parameter's index");
	}

	static class Methods {

		void foo(String bar, int baz) {
		}

		void bar(String value) {
		}

		void bar(long value) {
		}

	}

	static final class ExtendedMethods extends Methods {

	}

	static class GenericBase<T> {

		void save(T value) {
		}

	}

	static final class GenericChild extends GenericBase<String> {

		@Override
		void save(String value) {
		}

	}

	static final class StaticMethods {

		static void find(String value) {
		}

		void find(int value) {
		}

		static void only(String value) {
		}

	}

	interface Api {

		void get(int id);

	}

	interface OtherApi {

		void get(int id);

	}

	abstract static class AbstractApi implements Api {

	}

	public static class ApiBase {

		public void get(int id) {
		}

	}

	static final class InheritedApi extends ApiBase implements Api {

	}

	abstract static class TwoApis implements Api, OtherApi {

	}

}
