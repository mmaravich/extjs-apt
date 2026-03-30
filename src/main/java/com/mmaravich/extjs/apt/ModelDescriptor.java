package com.mmaravich.extjs.apt;

import java.util.List;

/** Describes an ExtJS model to generate. */
public record ModelDescriptor(
    String modelName,
    String extend,
    String targetFile,
    List<FieldDescriptor> fields
) {}
