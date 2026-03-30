package com.mmaravich.extjs.apt;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.util.List;

/**
 * Generates ExtJS JavaScript model code from a {@link ModelDescriptor}.
 *
 * <p>The output follows the standard Sencha ExtJS {@code Ext.define} pattern with a
 * {@code fields} array, mapping each {@link FieldDescriptor} to a JS object literal.
 */
public class ExtJsModelWriter {

    /**
     * Writes an ExtJS model definition to the given writer.
     *
     * @param model the model descriptor to render
     * @param out   the writer to write to
     * @throws IOException if an I/O error occurs
     */
    public void write(ModelDescriptor model, Writer out) throws IOException {
        var pw = new PrintWriter(out);

        pw.println("// This file is auto-generated. Do not edit manually — it will be overwritten.");
        pw.println();
        pw.println("Ext.define(\"" + model.modelName() + "\", {");
        pw.println("    extend: \"" + model.extend() + "\",");
        pw.println();

        List<FieldDescriptor> fields = model.fields();
        if (fields.isEmpty()) {
            pw.println("    fields: [],");
        } else {
            pw.println("    fields: [");
            for (var field : fields) {
                pw.println("        " + renderField(field) + ",");
            }
            pw.println("    ],");
        }

        pw.println("});");
        pw.flush();

        if (pw.checkError()) {
            throw new IOException("Error writing ExtJS model: " + model.modelName());
        }
    }

    private String renderField(FieldDescriptor field) {
        var sb = new StringBuilder();
        sb.append("{ name: \"").append(field.name()).append("\"");
        sb.append(", type: \"").append(jsType(field.type())).append("\"");

        if (field.dateFormat() != null && !field.dateFormat().isEmpty()) {
            sb.append(", dateFormat: \"").append(field.dateFormat()).append("\"");
        }
        if (field.readOnly()) {
            sb.append(", readOnly: true");
        }
        if (field.required()) {
            sb.append(", required: true");
        }

        sb.append(" }");
        return sb.toString();
    }

    private String jsType(ExtJsModelFieldType type) {
        return switch (type) {
            case STRING -> "string";
            case DATE -> "date";
            case NUMBER -> "number";
            case BOOLEAN -> "boolean";
            case ARRAY -> "array";
            case OBJECT -> "object";
        };
    }
}
