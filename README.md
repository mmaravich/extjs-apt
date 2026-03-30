# extjs-apt

An Annotation Processor Tool (APT) that generates [Sencha ExtJS](https://www.sencha.com/products/extjs/) model JavaScript files from annotated Java classes at compile time.

## How it works

Annotate a Java class with `@GenerateExtJsModel`. During compilation the processor reads each annotated class, inspects its fields, and writes a corresponding `.js` file containing an `Ext.define(...)` model definition.

Given this Java class:

```java
package com.acme.software;

import java.time.LocalDateTime;
import com.mmaravich.extjs.apt.GenerateExtJsModel;
import com.mmaravich.extjs.apt.ModelField;
import com.mmaravich.extjs.apt.ExtJsModelFieldType;

@GenerateExtJsModel(value = "SomeApp.model.Order")
public class Order {

    private String id;
    private String customerName;

    @ModelField(value = ExtJsModelFieldType.DATE, dateFormat = "c")
    private LocalDateTime createdAt;

    @ModelField(readOnly = true)
    private String status;
}
```

The processor generates `Order.js`:

```javascript
Ext.define("SomeApp.model.Order", {
    extend: "Ext.data.Model",

    fields: [
        { name: "id", type: "string" },
        { name: "customerName", type: "string" },
        { name: "createdAt", type: "date", dateFormat: "c" },
        { name: "status", type: "string", readOnly: true },
    ],
});
```

---

## Annotations

### `@GenerateExtJsModel`

Place on a Java class to mark it for processing.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `value` | `String` | simple class name | The ExtJS model name passed to `Ext.define()`. |
| `target` | `String` | `<ClassName>.js` | Output file path, relative to the output directory. Subdirectories are created automatically (e.g. `"models/Order.js"`). |
| `extend` | `String` | `"Ext.data.Model"` | The ExtJS base class. |

### `@ModelField`

Place on an instance field to override how it is rendered. All attributes are optional — omitting `@ModelField` entirely lets the processor infer the type from the Java type.

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `value` | `ExtJsModelFieldType` | inferred | ExtJS field type. If omitted, the Java type is mapped automatically (see table below). |
| `dateFormat` | `String` | `""` (omitted) | Date format string for `DATE` fields. Case-sensitive — passed through unchanged. |
| `readOnly` | `boolean` | `false` | Adds `readOnly: true` to the field definition. |
| `required` | `boolean` | `false` | Adds `required: true` to the field definition. |

### `ExtJsModelFieldType` enum

| Value | JS type string |
|-------|---------------|
| `STRING` | `"string"` |
| `DATE` | `"date"` |
| `NUMBER` | `"number"` |
| `BOOLEAN` | `"boolean"` |
| `ARRAY` | `"array"` |
| `OBJECT` | `"object"` |

---

## Java type inference

When `@ModelField` is absent (or present without an explicit `value`), the processor maps the Java field type to an ExtJS type automatically:

| Java type(s) | ExtJS type |
|---|---|
| `String`, `char`, `Character` | `string` |
| `byte`, `short`, `int`, `long`, `float`, `double` and their boxed wrappers; `BigDecimal` | `number` |
| `boolean`, `Boolean` | `boolean` |
| `Date`, `LocalDate`, `LocalDateTime`, `ZonedDateTime`, `OffsetDateTime`, `Calendar`, `java.sql.Date` | `date` |
| `List`, `Collection`, `Set`, `Queue`, `ArrayList`, `LinkedList`, any array (`T[]`) | `array` |
| Anything else | `string` |

Static fields are always ignored.

---

## Processor options

Options are passed to the Java compiler with the `-A` prefix.

| Option | Description |
|--------|-------------|
| `extjs.outputFolder` | Absolute path to a directory where generated `.js` files are written. The `target` value from `@GenerateExtJsModel` is appended to this path. When omitted, files are written to the standard annotation processor source output location. |

---

## Using with Gradle

### Kotlin DSL (`build.gradle.kts`)

```kotlin
dependencies {
    annotationProcessor("com.mmaravich:extjs-apt:1.0.0-SNAPSHOT")
}

tasks.compileJava {
    options.compilerArgs += listOf(
        "-Aextjs.outputFolder=${projectDir}/src/main/webapp/app"
    )
}
```

### Groovy DSL (`build.gradle`)

```groovy
dependencies {
    annotationProcessor 'com.mmaravich:extjs-apt:1.0.0-SNAPSHOT'
}

compileJava {
    options.compilerArgs += [
        "-Aextjs.outputFolder=${projectDir}/src/main/webapp/app"
    ]
}
```

### Using a local JAR

If you are not publishing to a Maven repository, reference the JAR directly.

**Kotlin DSL:**
```kotlin
dependencies {
    annotationProcessor(files("libs/extjs-apt-1.0.0-SNAPSHOT.jar"))
}
```

**Groovy DSL:**
```groovy
dependencies {
    annotationProcessor files('libs/extjs-apt-1.0.0-SNAPSHOT.jar')
}
```

### Generated file location

Without `extjs.outputFolder`, Gradle places the generated files under `build/generated/sources/annotationProcessor/`. To use them from a web application, set `extjs.outputFolder` to a directory inside your web resources:

```
-Aextjs.outputFolder=src/main/webapp/app/model
```

or in a `build.gradle.kts`:

```kotlin
tasks.compileJava {
    options.compilerArgs += listOf(
        "-Aextjs.outputFolder=${layout.projectDirectory.dir("src/main/webapp/app/model")}"
    )
}
```

---

## Building from source

```bash
./gradlew build
```

The processor JAR is produced at `build/libs/extjs-apt-1.0.0-SNAPSHOT.jar`.

Run the tests:

```bash
./gradlew test
```
