# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What is extjs-apt

`extjs-apt` is an Annotation Processor Tool for generating Sencha ExtJS model JavaScript files
from annotated Java classes. See `README.md` for user-facing documentation.

## Usage Guidelines

- **Documentation**: Ensure that all code is well-documented with clear comments and docstrings. Only write documentation if necessary.
- **Testing**: Include unit tests for each function or class to ensure reliability.
- **Version Control**: Follow Git best practices for commit messages and branch management.

## Processor options

All annotation processor options are prefixed with `extjs.` (e.g. `extjs.outputFolder`).
Add new options to `@SupportedOptions` on `ExtJsModelProcessor` and document them in `README.md`.

## Build system

Use Gradle as the build system for this project. Configure it to compile Java code, run tests, and package the application. Always use Gradle wrapper to ensure consistent build environment.

## Code style

- **Google Java Style** with 120-char line limit and 4-space indentation
- **Java 21**, but stick to Java 8 idioms where possible; `var` is encouraged but only where it aids readability
- No JUnit 4 (excluded from all classpaths); use JUnit 5
- Use pure Java as much as possible, avoiding unnecessary dependencies.
