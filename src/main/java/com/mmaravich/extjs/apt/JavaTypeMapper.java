package com.mmaravich.extjs.apt;

import java.util.Map;
import javax.lang.model.type.TypeMirror;

/** Maps Java {@link TypeMirror} instances to {@link ExtJsModelFieldType} enum values. */
public class JavaTypeMapper {

    private static final Map<String, ExtJsModelFieldType> TYPE_MAP;

    static {
        TYPE_MAP =
                Map.ofEntries(
                        // String / char
                        Map.entry("java.lang.String", ExtJsModelFieldType.STRING),
                        Map.entry("char", ExtJsModelFieldType.STRING),
                        Map.entry("java.lang.Character", ExtJsModelFieldType.STRING),
                        // Numeric primitives
                        Map.entry("byte", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Byte", ExtJsModelFieldType.NUMBER),
                        Map.entry("short", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Short", ExtJsModelFieldType.NUMBER),
                        Map.entry("int", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Integer", ExtJsModelFieldType.NUMBER),
                        Map.entry("long", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Long", ExtJsModelFieldType.NUMBER),
                        Map.entry("float", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Float", ExtJsModelFieldType.NUMBER),
                        Map.entry("double", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.lang.Double", ExtJsModelFieldType.NUMBER),
                        Map.entry("java.math.BigDecimal", ExtJsModelFieldType.NUMBER),
                        // Boolean
                        Map.entry("boolean", ExtJsModelFieldType.BOOLEAN),
                        Map.entry("java.lang.Boolean", ExtJsModelFieldType.BOOLEAN),
                        // Date / time
                        Map.entry("java.util.Date", ExtJsModelFieldType.DATE),
                        Map.entry("java.sql.Date", ExtJsModelFieldType.DATE),
                        Map.entry("java.time.LocalDate", ExtJsModelFieldType.DATE),
                        Map.entry("java.time.LocalDateTime", ExtJsModelFieldType.DATE),
                        Map.entry("java.time.ZonedDateTime", ExtJsModelFieldType.DATE),
                        Map.entry("java.time.OffsetDateTime", ExtJsModelFieldType.DATE),
                        Map.entry("java.util.Calendar", ExtJsModelFieldType.DATE),
                        // Collection types
                        Map.entry("java.util.List", ExtJsModelFieldType.ARRAY),
                        Map.entry("java.util.Collection", ExtJsModelFieldType.ARRAY),
                        Map.entry("java.util.Set", ExtJsModelFieldType.ARRAY),
                        Map.entry("java.util.Queue", ExtJsModelFieldType.ARRAY),
                        Map.entry("java.util.ArrayList", ExtJsModelFieldType.ARRAY),
                        Map.entry("java.util.LinkedList", ExtJsModelFieldType.ARRAY));
    }

    /**
     * Maps the given {@link TypeMirror} to an {@link ExtJsModelFieldType}.
     *
     * @param typeMirror the type mirror to map
     * @return the corresponding ExtJS model field type
     */
    public ExtJsModelFieldType map(TypeMirror typeMirror) {
        return map(typeMirror.toString());
    }

    /**
     * Maps a Java type name string to an {@link ExtJsModelFieldType}.
     *
     * <p>Handles parameterized types (strips generics before lookup) and array types (detected by
     * {@code []} suffix).
     *
     * @param typeName the fully-qualified Java type name
     * @return the corresponding ExtJS model field type
     */
    ExtJsModelFieldType map(String typeName) {
        if (typeName.endsWith("[]")) {
            return ExtJsModelFieldType.ARRAY;
        }

        // Strip generic type parameters, e.g. "java.util.List<java.lang.String>" -> "java.util.List"
        var baseType = typeName;
        int angleIndex = typeName.indexOf('<');
        if (angleIndex >= 0) {
            baseType = typeName.substring(0, angleIndex);
        }

        return TYPE_MAP.getOrDefault(baseType, ExtJsModelFieldType.STRING);
    }
}
