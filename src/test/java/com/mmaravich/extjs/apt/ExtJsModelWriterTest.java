package com.mmaravich.extjs.apt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExtJsModelWriterTest {

    private ExtJsModelWriter writer;

    @BeforeEach
    void setUp() {
        writer = new ExtJsModelWriter();
    }

    // Helper to build a ModelDescriptor with the default extend value.
    private ModelDescriptor model(String modelName, List<FieldDescriptor> fields) {
        return new ModelDescriptor(modelName, "Ext.data.Model", "unused", fields);
    }

    private String write(ModelDescriptor model) throws IOException {
        var sw = new StringWriter();
        writer.write(model, sw);
        return sw.toString();
    }

    // 1. Single string field — minimal output (name + type only)
    @Test
    void singleStringField_rendersNameAndTypeOnly() throws IOException {
        var field = new FieldDescriptor("id", ExtJsModelFieldType.STRING, "", false, false);
        var result = write(model("App.model.Foo", List.of(field)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "id", type: "string" },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 2. DATE field with dateFormat — verify dateFormat: "c" appears (exact value preserved)
    @Test
    void dateFieldWithDateFormat_rendersDateFormat() throws IOException {
        var field = new FieldDescriptor("orderCreated", ExtJsModelFieldType.DATE, "c", false, false);
        var result = write(model("App.model.Foo", List.of(field)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "orderCreated", type: "date", dateFormat: "c" },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 3. readOnly=true → readOnly: true in field object
    @Test
    void readOnlyTrue_rendersReadOnly() throws IOException {
        var field = new FieldDescriptor("status", ExtJsModelFieldType.STRING, "", true, false);
        var result = write(model("App.model.Foo", List.of(field)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "status", type: "string", readOnly: true },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 4. required=true → required: true in field object
    @Test
    void requiredTrue_rendersRequired() throws IOException {
        var field = new FieldDescriptor("name", ExtJsModelFieldType.STRING, "", false, true);
        var result = write(model("App.model.Foo", List.of(field)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "name", type: "string", required: true },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 5. All flags combined on one field (type=DATE, dateFormat="c", readOnly=true, required=true)
    @Test
    void allFlagsCombined_rendersAllProperties() throws IOException {
        var field = new FieldDescriptor("createdAt", ExtJsModelFieldType.DATE, "c", true, true);
        var result = write(model("App.model.Foo", List.of(field)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "createdAt", type: "date", dateFormat: "c", readOnly: true, required: true },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 6. Multiple fields — matches the reference example
    @Test
    void multipleFields_rendersReferenceExample() throws IOException {
        var idField = new FieldDescriptor("id", ExtJsModelFieldType.STRING, "", false, false);
        var dateField = new FieldDescriptor("orderCreated", ExtJsModelFieldType.DATE, "c", false, false);
        var result = write(model("SomeApp.model.TestDataModel", List.of(idField, dateField)));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("SomeApp.model.TestDataModel", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "id", type: "string" },
                        { name: "orderCreated", type: "date", dateFormat: "c" },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 7. Custom extend value — verify non-default extend is rendered correctly
    @Test
    void customExtend_rendersCorrectly() throws IOException {
        var model = new ModelDescriptor(
            "App.model.Foo",
            "App.model.Base",
            "unused",
            List.of(new FieldDescriptor("id", ExtJsModelFieldType.STRING, "", false, false))
        );
        var result = write(model);

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Foo", {
                    extend: "App.model.Base",

                    fields: [
                        { name: "id", type: "string" },
                    ],
                });
                """;
        assertEquals(expected, result);
    }

    // 8. Empty fields list — verify the fields section renders cleanly
    @Test
    void emptyFields_rendersCleanly() throws IOException {
        var result = write(model("App.model.Empty", List.of()));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Empty", {
                    extend: "Ext.data.Model",

                    fields: [],
                });
                """;
        assertEquals(expected, result);
    }

    // 9. All six types — verify each ExtJsModelFieldType renders its correct JS type string
    @Test
    void allFieldTypes_renderCorrectJsStrings() throws IOException {
        var fields = List.of(
            new FieldDescriptor("f1", ExtJsModelFieldType.STRING, "", false, false),
            new FieldDescriptor("f2", ExtJsModelFieldType.DATE, "", false, false),
            new FieldDescriptor("f3", ExtJsModelFieldType.NUMBER, "", false, false),
            new FieldDescriptor("f4", ExtJsModelFieldType.BOOLEAN, "", false, false),
            new FieldDescriptor("f5", ExtJsModelFieldType.ARRAY, "", false, false),
            new FieldDescriptor("f6", ExtJsModelFieldType.OBJECT, "", false, false)
        );
        var result = write(model("App.model.Types", fields));

        var expected = """
                // This file is auto-generated. Do not edit manually — it will be overwritten.

                Ext.define("App.model.Types", {
                    extend: "Ext.data.Model",

                    fields: [
                        { name: "f1", type: "string" },
                        { name: "f2", type: "date" },
                        { name: "f3", type: "number" },
                        { name: "f4", type: "boolean" },
                        { name: "f5", type: "array" },
                        { name: "f6", type: "object" },
                    ],
                });
                """;
        assertEquals(expected, result);
    }
}
