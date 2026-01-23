# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2025-01-XX

### Added

- Initial release of MaskMe library
- Annotation-based field masking with `@MaskMe` annotation
- Built-in conditions: `AlwaysMaskMeCondition`, `MaskMeOnInput`
- Framework integration support (Spring, Quarkus, Pure Java)
- Custom condition creation via `MaskMeCondition` interface
- Custom converter system with priority-based execution
- Field reference patterns with `{fieldName}` syntax
- Configurable field reference patterns (curly braces, square brackets, etc.)
- Nested object masking support
- `@ExcludeMaskMe` annotation to skip masking on specific fields
- Thread-safe implementation with ThreadLocal management
- Scoped converter registry (Global, Thread-Local, Request-Scoped)
- Comprehensive type conversion system:
    - Primitive types (int, boolean, char, etc.)
    - Number types (BigDecimal, BigInteger, Long, Double, etc.)
    - Date/Time types (LocalDate, LocalDateTime, Instant, etc.)
    - Special types (UUID, File, Path, Enum)
    - String types with field referencing
    - Fallback converter for unknown types
- Zero-overhead logging system (disabled by default)
- `MaskMeInitializer` utility for automatic cleanup
- `MaskMeProcessor` for manual processing with fine-grained control
- Framework-agnostic design with provider pattern
- Memory leak prevention with proper cleanup methods
- Support for Java Records and regular classes
- Comprehensive documentation:
    - Quick start guide
    - Spring Framework integration guide
    - Quarkus Framework integration guide
    - Pure Java integration guide
    - Custom conditions and field patterns guide
    - Custom converters guide
    - Library architecture documentation
- Example projects for Spring, Quarkus, and Pure Java
- Extensive test coverage with unit and integration tests

### Features

- **Framework Agnostic**: Works with Spring, Quarkus, or pure Java
- **Type Safe**: Comprehensive type conversion with proper error handling
- **Thread Safe**: Proper ThreadLocal management and concurrent request handling
- **Zero Dependencies**: No runtime dependencies required
- **Extensible**: Easy to create custom conditions and converters
- **Performance**: Zero-overhead logging, efficient reflection usage
- **Memory Safe**: Automatic cleanup prevents memory leaks

### Documentation

- README with quick start and feature overview
- Detailed framework-specific integration guides
- Architecture documentation for contributors
- Best practices and troubleshooting guides
- Code examples and use cases
- API documentation (Javadoc)

### Technical Details

- Java 17+ required
- Maven-based build system
- Comprehensive test suite with high coverage
- Thread-safe implementation
- No external runtime dependencies

---

## [Unreleased]

### Planned

- Additional built-in conditions (role-based, time-based)
- Performance optimizations
- Additional converter types
- Enhanced logging capabilities
- Metrics and monitoring support

---

[1.0.0]: https://github.com/JAVA-MSDT/maskme/releases/tag/v1.0.0
