package com.mmaravich.extjs.apt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integration tests for {@link ExtJsModelProcessor}.
 *
 * <p>Each test writes a small annotated Java class to a temp directory, runs it through the
 * Java compiler with {@link ExtJsModelProcessor} registered, then asserts the generated
 * {@code .js} file matches the expected output.
 */
class ExtJsModelProcessorTest {

    /**
     * Resolves the classpath entry that contains the given class. Used to put the project's
     * own compiled classes on the compilation task's classpath so the annotations are found.
     */
    private static String classpathFor(Class<?> clazz) {
        String resourceName = clazz.getName().replace('.', '/') + ".class";
        var url = clazz.getClassLoader().getResource(resourceName);
        if (url == null) {
            throw new IllegalStateException("Cannot locate classpath entry for " + clazz.getName());
        }
        String path = url.getPath();
        // Strip the package path suffix to get the root classpath entry.
        String suffix = "/" + resourceName;
        if (path.endsWith(suffix)) {
            path = path.substring(0, path.length() - suffix.length());
        }
        return path;
    }

    /**
     * Compiles the given Java source string through {@link ExtJsModelProcessor}, writing
     * generated resources into {@code outputDir}.
     *
     * @return {@code true} if compilation succeeded
     */
    private boolean compile(String javaSource, String className, Path sourceDir, Path outputDir)
            throws Exception {
        return compile(javaSource, className, sourceDir, outputDir, List.of());
    }

    /**
     * Compiles the given Java source string through {@link ExtJsModelProcessor} with additional
     * compiler options (e.g. {@code -Aextjs.outputFolder=...}).
     *
     * @return {@code true} if compilation succeeded
     */
    private boolean compile(String javaSource, String className, Path sourceDir, Path outputDir,
            List<String> compilerOptions) throws Exception {
        Path javaFile = sourceDir.resolve(className + ".java");
        Files.writeString(javaFile, javaSource);

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null)) {
            fileManager.setLocation(StandardLocation.SOURCE_OUTPUT, List.of(outputDir.toFile()));
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, List.of(outputDir.toFile()));

            // Put the project's compiled classes on the classpath so annotation imports resolve.
            String projectClasspath = classpathFor(GenerateExtJsModel.class);
            fileManager.setLocation(
                    StandardLocation.CLASS_PATH, List.of(new File(projectClasspath)));

            Iterable<? extends JavaFileObject> sources =
                    fileManager.getJavaFileObjects(javaFile.toFile());

            JavaCompiler.CompilationTask task =
                    compiler.getTask(null, fileManager, null, compilerOptions, null, sources);
            task.setProcessors(List.of(new ExtJsModelProcessor()));

            return task.call();
        }
    }

    // -------------------------------------------------------------------------
    // Test 1 — Basic: type inference (mirrors the user's example)
    // -------------------------------------------------------------------------

    @Test
    void basicTypeInference_generatesCorrectModel(@TempDir Path tempDir) throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");

        String source =
                """
                package com.acme;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                @GenerateExtJsModel(value = "SomeApp.model.TestDataModel")
                public class TestDataClass {
                    private String id;
                }
                """;

        boolean success = compile(source, "TestDataClass", sourceDir, outputDir);
        assertTrue(success, "Compilation should succeed");

        String generated = Files.readString(outputDir.resolve("TestDataClass.js"));
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("SomeApp.model.TestDataModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "id", type: "string" },
                    ],
                });
                """;
        assertEquals(expected, generated);
    }

    // -------------------------------------------------------------------------
    // Test 2 — Explicit @ModelField with dateFormat
    // -------------------------------------------------------------------------

    @Test
    void explicitModelFieldWithDateFormat_generatesCorrectModel(@TempDir Path tempDir)
            throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");

        String source =
                """
                package com.acme;
                import java.time.LocalDateTime;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                import com.mmaravich.extjs.apt.ModelField;
                import com.mmaravich.extjs.apt.ExtJsModelFieldType;
                @GenerateExtJsModel(value = "SomeApp.model.TestDataModel")
                public class TestDataClass {
                    private String id;
                    @ModelField(value = ExtJsModelFieldType.DATE, dateFormat = "c")
                    private LocalDateTime orderCreated;
                }
                """;

        boolean success = compile(source, "TestDataClass", sourceDir, outputDir);
        assertTrue(success, "Compilation should succeed");

        String generated = Files.readString(outputDir.resolve("TestDataClass.js"));
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("SomeApp.model.TestDataModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "id", type: "string" },
                        { name: "orderCreated", type: "date", dateFormat: "c" },
                    ],
                });
                """;
        assertEquals(expected, generated);
    }

    // -------------------------------------------------------------------------
    // Test 3 — readOnly and required flags; @ModelField without explicit value → infer type
    // -------------------------------------------------------------------------

    @Test
    void readOnlyAndRequiredFlags_inferTypeFromJava(@TempDir Path tempDir) throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");

        String source =
                """
                package com.acme;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                import com.mmaravich.extjs.apt.ModelField;
                @GenerateExtJsModel(value = "MyModel")
                public class FlaggedClass {
                    @ModelField(readOnly = true, required = true)
                    private String name;
                }
                """;

        boolean success = compile(source, "FlaggedClass", sourceDir, outputDir);
        assertTrue(success, "Compilation should succeed");

        String generated = Files.readString(outputDir.resolve("FlaggedClass.js"));
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("MyModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "name", type: "string", readOnly: true, required: true },
                    ],
                });
                """;
        assertEquals(expected, generated);
    }

    // -------------------------------------------------------------------------
    // Test 4 — Custom target file, custom extend, default model name, empty fields
    // -------------------------------------------------------------------------

    @Test
    void customTargetAndExtend_defaultModelName_emptyFields(@TempDir Path tempDir) throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");

        String source =
                """
                package com.acme;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                @GenerateExtJsModel(target = "models/MyModel.js", extend = "App.Base")
                public class CustomClass {
                }
                """;

        boolean success = compile(source, "CustomClass", sourceDir, outputDir);
        assertTrue(success, "Compilation should succeed");

        // The Filer writes relative to SOURCE_OUTPUT; intermediate dirs may need to exist.
        Path generatedFile = outputDir.resolve("models/MyModel.js");
        assertTrue(Files.exists(generatedFile), "Expected generated file at " + generatedFile);

        String generated = Files.readString(generatedFile);
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("CustomClass", {
                    extend: "App.Base",

                    fields: [],
                });
                """;
        assertEquals(expected, generated);
    }

    // -------------------------------------------------------------------------
    // Test 5 — Static fields are ignored
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // Test 6 — outputFolder option: file written to custom folder, not SOURCE_OUTPUT
    // -------------------------------------------------------------------------

    @Test
    void outputFolderOption_writesFileToSpecifiedFolder(@TempDir Path tempDir) throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");
        Path customOutputFolder = Files.createTempDirectory(tempDir, "custom");

        String source =
                """
                package com.acme;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                @GenerateExtJsModel(value = "SomeApp.model.TestDataModel")
                public class TestDataClass {
                    private String id;
                }
                """;

        boolean success = compile(source, "TestDataClass", sourceDir, outputDir,
                List.of("-Aextjs.outputFolder=" + customOutputFolder.toAbsolutePath()));
        assertTrue(success, "Compilation should succeed");

        // File must appear in the custom folder, NOT in the standard SOURCE_OUTPUT.
        assertTrue(Files.exists(customOutputFolder.resolve("TestDataClass.js")),
                "Expected generated file in outputFolder");
        assertTrue(Files.notExists(outputDir.resolve("TestDataClass.js")),
                "File must not be written to SOURCE_OUTPUT when outputFolder is set");

        String generated = Files.readString(customOutputFolder.resolve("TestDataClass.js"));
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("SomeApp.model.TestDataModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "id", type: "string" },
                    ],
                });
                """;
        assertEquals(expected, generated);
    }



    @Test
    void staticFieldsAreIgnored_onlyNonStaticFieldsGenerated(@TempDir Path tempDir)
            throws Exception {
        Path sourceDir = Files.createTempDirectory(tempDir, "src");
        Path outputDir = Files.createTempDirectory(tempDir, "out");

        String source =
                """
                package com.acme;
                import com.mmaravich.extjs.apt.GenerateExtJsModel;
                @GenerateExtJsModel(value = "MyModel")
                public class WithStatic {
                    public static final String CONSTANT = "value";
                    private String name;
                }
                """;

        boolean success = compile(source, "WithStatic", sourceDir, outputDir);
        assertTrue(success, "Compilation should succeed");

        String generated = Files.readString(outputDir.resolve("WithStatic.js"));
        String expected =
                """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("MyModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "name", type: "string" },
                    ],
                });
                """;
        assertEquals(expected, generated);
    }
}
