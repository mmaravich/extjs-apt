package com.mmaravich.extjs.apt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JavaTypeMapperTest {

    private JavaTypeMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JavaTypeMapper();
    }

    // --- Primitive types ---

    @Test
    void int_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("int"));
    }

    @Test
    void long_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("long"));
    }

    @Test
    void double_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("double"));
    }

    @Test
    void float_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("float"));
    }

    @Test
    void boolean_mapsToBoolean() {
        assertEquals(ExtJsModelFieldType.BOOLEAN, mapper.map("boolean"));
    }

    @Test
    void char_mapsToString() {
        assertEquals(ExtJsModelFieldType.STRING, mapper.map("char"));
    }

    @Test
    void byte_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("byte"));
    }

    @Test
    void short_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("short"));
    }

    // --- Boxed types ---

    @Test
    void javaLangInteger_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Integer"));
    }

    @Test
    void javaLangLong_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Long"));
    }

    @Test
    void javaLangDouble_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Double"));
    }

    @Test
    void javaLangFloat_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Float"));
    }

    @Test
    void javaLangBoolean_mapsToBoolean() {
        assertEquals(ExtJsModelFieldType.BOOLEAN, mapper.map("java.lang.Boolean"));
    }

    @Test
    void javaLangCharacter_mapsToString() {
        assertEquals(ExtJsModelFieldType.STRING, mapper.map("java.lang.Character"));
    }

    @Test
    void javaLangByte_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Byte"));
    }

    @Test
    void javaLangShort_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.lang.Short"));
    }

    // --- String ---

    @Test
    void javaLangString_mapsToString() {
        assertEquals(ExtJsModelFieldType.STRING, mapper.map("java.lang.String"));
    }

    // --- BigDecimal ---

    @Test
    void javaMathBigDecimal_mapsToNumber() {
        assertEquals(ExtJsModelFieldType.NUMBER, mapper.map("java.math.BigDecimal"));
    }

    // --- Date / time types ---

    @Test
    void javaUtilDate_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.util.Date"));
    }

    @Test
    void javaSqlDate_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.sql.Date"));
    }

    @Test
    void javaTimeLocalDate_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.time.LocalDate"));
    }

    @Test
    void javaTimeLocalDateTime_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.time.LocalDateTime"));
    }

    @Test
    void javaTimeZonedDateTime_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.time.ZonedDateTime"));
    }

    @Test
    void javaTimeOffsetDateTime_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.time.OffsetDateTime"));
    }

    @Test
    void javaUtilCalendar_mapsToDate() {
        assertEquals(ExtJsModelFieldType.DATE, mapper.map("java.util.Calendar"));
    }

    // --- Collection types ---

    @Test
    void javaUtilList_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.util.List"));
    }

    @Test
    void javaUtilCollection_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.util.Collection"));
    }

    @Test
    void javaUtilSet_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.util.Set"));
    }

    @Test
    void javaUtilQueue_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.util.Queue"));
    }

    // --- Parameterized type (generic stripping) ---

    @Test
    void parameterizedList_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.util.List<java.lang.String>"));
    }

    // --- Array type ---

    @Test
    void stringArray_mapsToArray() {
        assertEquals(ExtJsModelFieldType.ARRAY, mapper.map("java.lang.String[]"));
    }

    // --- Unknown / default ---

    @Test
    void unknownType_mapsToString() {
        assertEquals(ExtJsModelFieldType.STRING, mapper.map("com.example.SomeClass"));
    }
}
