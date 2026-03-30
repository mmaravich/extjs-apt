package com.mmaravich.extjs.apt;

/** Describes a single field in an ExtJS model. */
public record FieldDescriptor(
    String name,
    ExtJsModelFieldType type,
    String dateFormat,   // empty string = not set
    boolean readOnly,
    boolean required
) {}
