package io.quarkus.gizmo2;

import java.lang.constant.ClassDesc;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import io.quarkus.gizmo2.creator.ClassCreator;
import io.quarkus.gizmo2.creator.InterfaceCreator;
import io.quarkus.gizmo2.impl.GizmoImpl;
import io.quarkus.gizmo2.transformer.ClassTransformer;

/**
 * A simplified class file writer.
 */
public sealed interface Gizmo permits GizmoImpl {

    /**
     * {@return a new Gizmo which outputs to the given handler by default}
     *
     * @param outputHandler the output handler (must not be {@code null})
     */
    static Gizmo create(ClassOutput outputHandler) {
        return new GizmoImpl(outputHandler);
    }

    /**
     * {@return a new Gizmo which does not output classes by default}
     */
    static Gizmo create() {
        return GizmoImpl.DEFAULT;
    }

    /**
     * {@return a Gizmo instance which uses the given output handler}
     *
     * @param outputHandler the output handler (must not be {@code null})
     */
    Gizmo withOutput(ClassOutput outputHandler);

    /**
     * {@return a Gizmo instance which has debug info output enabled or disabled}
     * <p>
     * By default, debug info is included.
     *
     * @param debugInfo {@code true} to include debug info, or {@code false} to exclude debug info
     */
    Gizmo withDebugInfo(boolean debugInfo);

    /**
     * {@return a Gizmo instance which has parameters output enabled or disabled}
     * This setting affects whether method parameter names are recorded in a {@code MethodParameters}
     * attribute, which is separate from debug info and appears when using runtime reflection.
     * Some frameworks require this attribute to be present.
     * <p>
     * By default, parameter name info is included.
     *
     * @param parameters {@code true} to include parameter name info, or {@code false} to exclude parameter name info
     */
    Gizmo withParameters(boolean parameters);

    /**
     * {@return a Gizmo instance which emits lambdas as anonymous classes if the parameter is {@code true}}
     * When enabled, lambda bodies are not generated into synthetic methods on the generated class,
     * but into additional anonymous classes. Further, lambda instances are not obtained through invokedynamic,
     * but through regular instantiation of the additional anonymous classes.
     * <p>
     * This doesn't affect runtime semantics of generated code, but it does affect the number
     * of generated classes and, as of this writing, also runtime memory consumption.
     * <p>
     * By default, lambdas are <em>not</em> generated as anonymous classes.
     *
     * @param lambdasAsAnonymousClasses whether lambdas should be generated as anonymous classes
     * @deprecated Use {@link #withLambdaStrategy(LambdaStrategy) withLambdaStrategy(LambdaStrategy.ANONYMOUS_CLASS)}
     *             instead.
     */
    @Deprecated
    default Gizmo withLambdasAsAnonymousClasses(boolean lambdasAsAnonymousClasses) {
        return withLambdaStrategy(lambdasAsAnonymousClasses ? LambdaStrategy.ANONYMOUS_CLASS : LambdaStrategy.OPTIMIZED);
    }

    /**
     * {@return a Gizmo instance which translates lambdas according to the given strategy}
     * The default lambda translation strategy is {@link LambdaStrategy#OPTIMIZED}.
     *
     * @param lambdaStrategy the lambda translation strategy to use (must not be {@code null})
     */
    Gizmo withLambdaStrategy(LambdaStrategy lambdaStrategy);

    /**
     * {@return a Gizmo instance which has source code generation enabled or disabled}
     * When enabled, pseudo-Java source files are generated alongside class files,
     * and source file name and line number information is embedded into the bytecode.
     * <p>
     * By default, source generation is disabled.
     *
     * @param sourceGeneration {@code true} to enable source generation, or {@code false} to disable it
     */
    Gizmo withSourceGeneration(boolean sourceGeneration);

    /**
     * {@return a Gizmo instance which uses the default modifiers configured by the given configurator}
     *
     * @param builder the builder for the defaults (must not be {@code null})
     */
    Gizmo withDefaultModifiers(Consumer<ModifierConfigurator> builder);

    /**
     * {@return a Gizmo instance which generates classes with the given class file version}
     * When set, all classes and interfaces created by the returned instance will
     * use the specified version by default, unless overridden per-class via
     * {@link io.quarkus.gizmo2.creator.TypeCreator#setVersion(ClassVersion)}.
     * <p>
     * If not called, generated classes default to Java 17.
     *
     * @param version the class file version (must not be {@code null})
     */
    Gizmo withVersion(ClassVersion version);

    /**
     * Transform an existing class or interface.
     * <p>
     * The builder records the changes to make; they are applied when it returns.
     * Members which are not changed or removed, including the code of existing methods, are copied unchanged.
     * The transformed class is returned and is <em>not</em> written to this instance's {@link ClassOutput}.
     *
     * @param classBytes the class file bytes to transform (must not be {@code null})
     * @param builder the builder for the transformation (must not be {@code null})
     * @return the transformed class file bytes (not {@code null})
     */
    byte[] transform(byte[] classBytes, Consumer<ClassTransformer> builder);

    /**
     * {@return a function which transforms existing classes or interfaces}
     * The function accepts a class name, which it ignores, and the class file bytes, and returns the
     * transformed class file bytes as {@link #transform(byte[], Consumer)} does.
     * Its signature matches the input transformer of Quarkus' {@code BytecodeTransformerBuildItem}.
     * The builder runs once for each class that the function transforms.
     *
     * @param builder the builder for the transformation (must not be {@code null})
     */
    BiFunction<String, byte[], byte[]> transform(Consumer<ClassTransformer> builder);

    /**
     * Add a new class.
     *
     * @param name the fully qualified (dot-separated) binary class name (must not be {@code null})
     * @param builder the builder for the class (must not be {@code null})
     * @return the descriptor of the created class (not {@code null})
     */
    default ClassDesc class_(String name, Consumer<ClassCreator> builder) {
        return class_(ClassDesc.of(name), builder);
    }

    /**
     * Add a new class.
     *
     * @param desc the class descriptor (must not be {@code null})
     * @param builder the builder for the class (must not be {@code null})
     * @return the descriptor given for {@code desc}
     */
    ClassDesc class_(ClassDesc desc, Consumer<ClassCreator> builder);

    /**
     * Add a new interface.
     *
     * @param name the fully qualified (dot-separated) binary class name
     * @param builder the builder for the interface (must not be {@code null})
     * @return the descriptor of the created interface (not {@code null})
     */
    default ClassDesc interface_(String name, Consumer<InterfaceCreator> builder) {
        return interface_(ClassDesc.of(name), builder);
    }

    /**
     * Add a new interface.
     *
     * @param desc the class descriptor (must not be {@code null})
     * @param builder the builder for the class (must not be {@code null})
     * @return the descriptor given for {@code desc}
     */
    ClassDesc interface_(ClassDesc desc, Consumer<InterfaceCreator> builder);

    // todo: enum, record, @interface
}
