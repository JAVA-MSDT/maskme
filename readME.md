# MaskMe - Field Masking Library

## 📋 Overview

MaskMe is a modern, annotation-based Java library for dynamically masking sensitive data in objects. It supports both regular Java classes and Java Records, with conditional masking based on runtime inputs and framework integration.

## 🚀 Key Features

- ✅ **Annotation-based masking** - Simple `@MaskMe` annotation
- ✅ **Conditional masking** – Mask based on runtime conditions
- ✅ **Framework-agnostic** - Works with Spring, Quarkus, or pure Java
- ✅ **Thread-safe** - Proper handling of concurrent requests
- ✅ **Supports Classes and Records** - Full Java 17+ support
- ✅ **Field referencing** – Dynamic field referencing with `{fieldName}` syntax
- ✅ **Type-safe** - Comprehensive type conversion system
- ✅ **Custom converters** - Override default behavior
- ✅ **No modification of originals** – Returns new masked instances

## 📦 Installation

### Maven
```xml
<dependency>
    <groupId>com.javamsdt</groupId>
    <artifactId>maskme</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle
```groovy
implementation 'com.javamsdt:maskme:1.0.0'
```

## 🚀 Quick Start

### 1. Annotate Your Data

```java
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "****")
    String password,
    
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "{name}@masked.com")
    String email,
    
    String name // Used in field reference above
) {}
```

### 2. Use in Your Application

```java
@RestController
public class UserController {
    
    @GetMapping("/user/{id}")
    public UserDto getUser(@PathVariable Long id,
                          @RequestHeader("X-Mask-Level") String maskLevel) {
        
        UserDto dto = userService.getUserDto(id);
        return MaskMeInitializer.mask(dto, MaskMeOnInput.class, maskLevel);
    }
}
```

## 📚 Documentation

### 🔧 **Logging Configuration**

MaskMe includes zero-overhead logging that's disabled by default for production performance. Enable it for debugging and monitoring.

#### **Configuration Options**

**Via application.properties:**
```properties
maskme.logging.enabled=true
maskme.logging.level=DEBUG
```

**Via application.yml:**
```yaml
maskme:
  logging:
    enabled: true
    level: INFO
```

**Via environment variables:**
```bash
export MASKME_LOGGING_ENABLED=true
export MASKME_LOGGING_LEVEL=WARN
```

**Programmatically:**
```java
class AppConfig {
    private void dummyConfig() {
        // Enable with specific level
        MaskMeLogger.enable(Level.DEBUG);

        // Disable completely
        MaskMeLogger.disable();
    }

}
```

#### **Log Levels**
- `DEBUG`: Detailed operation traces (condition creation, field processing)
- `INFO`: High-level operations (processor initialization, framework setup)
- `WARN`: Recoverable issues (fallback conversions, missing fields)
- `ERROR`: Critical failures (condition creation errors, invalid inputs)

#### **What Gets Logged**
- Framework provider registration
- Condition creation and evaluation
- Field type conversions
- Placeholder replacements
- Processing errors and fallbacks

#### **Performance Notes**
- **Zero cost when disabled** - No performance impact in production
- Uses lazy evaluation with suppliers for expensive operations
- Thread-safe logging with minimal overhead

### 📖 **Detailed Guides**

| Guide                                                                                   | Description                                                         |
|-----------------------------------------------------------------------------------------|---------------------------------------------------------------------|
| **[Library Architecture](docs/library-internal-architecture.md)**                       | Technical details about internal structure and design patterns      |
| **[Spring Framework Integration](docs/spring-framework-guide.md)**                      | Complete Spring Boot setup, configuration, and usage examples       |
| **[Quarkus Framework Integration](docs/quarkus-framework-guide.md)**                    | CDI integration, native compilation, and Quarkus-specific features  |
| **[Custom Conditions & Field Patterns](docs/custom-conditions-and-field-patterns.md)**  | Creating custom masking conditions and configuring field patterns   |
| **[Custom Converters](docs/Converter.md)**                                              | Creating and using custom type converters for advanced masking      |

### 🔧 **Core Concepts**

- **Conditions**: Control when fields should be masked
- **Converters**: Handle type conversion for mask values
- **Field References**: Use `{fieldName}` to reference other field values
- **Framework Integration**: Leverage dependency injection in Spring/Quarkus
- **Thread Safety**: Built-in ThreadLocal management

### ⚡ **Quick Examples**

#### Basic Masking
```java
// Always mask
@MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "***")
String sensitiveData;

// Conditional masking
@MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "HIDDEN")
String conditionalData;
```

#### Field References
```java
@MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "{firstName}@company.com")
String email; // Results in "john@company.com" if firstName is "john"
```

#### Multiple Conditions
```java
@MaskMe(conditions = {RoleBasedCondition.class, EnvironmentCondition.class})
String data; // Masked if ANY condition returns true
```

## 🔍 Troubleshooting

### Common Issues

1. **NoSuchBeanDefinitionException** (Spring/Quarkus)
   - Declare built-in conditions as beans in your configuration
   - See framework-specific guides for details

2. **Memory leaks**
   - Use `MaskMeInitializer` for automatic cleanup (recommended)
   - Or always use `clearInputs()` in finally blocks

3. **Type conversion errors**
   - Provide valid mask values for the field type
   - Check supported types in converter documentation

## 📄 License

This software is **freely available** under the **GNU Affero General Public License v3.0 (AGPLv3)**.

### What this means for you:
*   ✅ **Individuals, students, and open-source projects** can use, modify, and share this library freely.
*   ✅ **Internal company use** (not distributed or offered as a service) is typically permitted.
*   ⚠️  **The AGPLv3 "copyleft" condition applies:** If you modify this library and offer it **as a service** (SaaS, web API, etc.), you **must publicly release the source code** of your modifications.

### Need a commercial license?

**For [commercial licensing](LICENSE.md) inquiries, please contact:**  
**Ahmed Samy** 📧 serenitydiver@hotmail.com

---

**Happy Masking! 🔒**