package com.mmaravich.extjs.apt;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to generate Sencha ExtJS model classes from Java entities.
 */
@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.TYPE)
public @interface GenerateExtJsModel {

  /**
   * The name of the generated ExtJS model class. If not specified, defaults to the Java class name.
   */
  String value() default "";

  /**
   * The filename of the generated ExtJS model file. If not specified, defaults to the Java class name with ".js" extension.
   * Filename is relative to the output directory specified in the annotation processor configuration. Folders will be created as needed.
   */
  String target() default "";

  /**
   * The base class for the generated ExtJS model. Defaults to `Ext.data.Model`.
   */
  String extend() default "Ext.data.Model";

}
