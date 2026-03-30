package com.mmaravich.extjs.apt;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation used to customize the model code generation for a particular field.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.SOURCE)
public @interface ModelField {

  /**
   * Field type. If blank, the type will be inferred from the Java field type.
   */
  ExtJsModelFieldType value() default ExtJsModelFieldType.STRING;

  /**
   * If field type is DATE and this value is provided, it will be used as the date format in the generated ExtJS model.
   */
  String dateFormat() default "";

  /**
   * Mark this field as read-only in the generated ExtJS model.
   */
  boolean readOnly() default false;

  /**
   * Mark this field as required in the generated model.
   */
  boolean required() default false;

}
