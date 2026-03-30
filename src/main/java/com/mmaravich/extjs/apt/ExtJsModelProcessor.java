package com.mmaravich.extjs.apt;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedOptions;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.tools.Diagnostic.Kind;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

/**
 * Annotation processor that generates Sencha ExtJS model JavaScript files from Java classes
 * annotated with {@link GenerateExtJsModel}.
 */
@SupportedAnnotationTypes("com.mmaravich.extjs.apt.GenerateExtJsModel")
@SupportedOptions("extjs.outputFolder")
@SupportedSourceVersion(SourceVersion.RELEASE_8)
public class ExtJsModelProcessor extends AbstractProcessor {

    private final JavaTypeMapper typeMapper = new JavaTypeMapper();

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
      System.out.println("ExtJs APT processing source code...");
        for (Element element : roundEnv.getElementsAnnotatedWith(GenerateExtJsModel.class)) {
            if (!(element instanceof TypeElement typeElement)) {
                continue;
            }
            try {
                processTypeElement(typeElement);
            } catch (Exception e) {
                processingEnv
                        .getMessager()
                        .printMessage(
                                Kind.ERROR,
                                "Failed to generate ExtJS model for "
                                        + typeElement.getQualifiedName()
                                        + ": "
                                        + e.getMessage(),
                                typeElement);
                continue;
            }
        }
      System.out.println("ExtJs APT done processing source code.");
        return true;
    }

    private void processTypeElement(TypeElement typeElement) throws IOException {
        GenerateExtJsModel annotation = typeElement.getAnnotation(GenerateExtJsModel.class);

        // Resolve model name: use annotation value if non-empty, else simple class name.
        String modelName = annotation.value().isEmpty()
                ? typeElement.getSimpleName().toString()
                : annotation.value();

      System.out.println("ExtJs APT processing model: " + modelName);

        String extend = annotation.extend();

        // Resolve target file: use annotation target if non-empty, else class name + ".js".
        String targetFile = annotation.target().isEmpty()
                ? typeElement.getSimpleName().toString() + ".js"
                : annotation.target();

        List<FieldDescriptor> fields = collectFields(typeElement);

        ModelDescriptor descriptor = new ModelDescriptor(modelName, extend, targetFile, fields);

        String outputFolder = processingEnv.getOptions().get("extjs.outputFolder");
        if (outputFolder != null && !outputFolder.isEmpty()) {
            Path outputPath = Paths.get(outputFolder).resolve(targetFile);
            Files.createDirectories(outputPath.getParent());
            try (Writer writer = Files.newBufferedWriter(outputPath)) {
                new ExtJsModelWriter().write(descriptor, writer);
            }
        } else {
            FileObject fileObject = processingEnv
                    .getFiler()
                    .createResource(StandardLocation.SOURCE_OUTPUT, "", targetFile);
            try (Writer writer = fileObject.openWriter()) {
                new ExtJsModelWriter().write(descriptor, writer);
            }
        }
    }

    private List<FieldDescriptor> collectFields(TypeElement typeElement) {
        List<FieldDescriptor> fields = new ArrayList<>();

        for (Element enclosed : typeElement.getEnclosedElements()) {
            if (enclosed.getKind() != ElementKind.FIELD) {
                continue;
            }
            if (enclosed.getModifiers().contains(Modifier.STATIC)) {
                continue;
            }

            VariableElement variableElement = (VariableElement) enclosed;
            String fieldName = variableElement.getSimpleName().toString();

            ModelField modelField = enclosed.getAnnotation(ModelField.class);

            ExtJsModelFieldType fieldType;
            String dateFormat;
            boolean readOnly;
            boolean required;

            if (modelField == null) {
                // No @ModelField: infer type from Java type, no extra options.
                fieldType = typeMapper.map(variableElement.asType());
                dateFormat = "";
                readOnly = false;
                required = false;
            } else {
                // @ModelField present: check whether 'value' was explicitly set.
                boolean typeExplicitlySet = isValueExplicitlySet(enclosed);
                fieldType = typeExplicitlySet ? modelField.value() : typeMapper.map(variableElement.asType());
                dateFormat = modelField.dateFormat();
                readOnly = modelField.readOnly();
                required = modelField.required();
            }

            fields.add(new FieldDescriptor(fieldName, fieldType, dateFormat, readOnly, required));
        }

        return fields;
    }

    /**
     * Returns {@code true} if the {@code value} element of the {@link ModelField} annotation
     * was explicitly set by the programmer (i.e., not relying on the default).
     *
     * <p>This is determined by inspecting {@link AnnotationMirror#getElementValues()}, which only
     * includes values that were explicitly present in the source, unlike
     * {@code getElementValuesWithDefaults()}.
     */
    private boolean isValueExplicitlySet(Element element) {
        for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
            // Find the @ModelField annotation mirror.
            if (!mirror.getAnnotationType()
                    .asElement()
                    .getSimpleName()
                    .contentEquals("ModelField")) {
                continue;
            }
            // Check whether a key named "value" was explicitly provided.
            for (var entry : mirror.getElementValues().entrySet()) {
                if (entry.getKey().getSimpleName().contentEquals("value")) {
                    return true;
                }
            }
        }
        return false;
    }
}
