# Field Masking

## 📋 Overview

The Field Masking is a modern, annotation-based solution for dynamically masking sensitive data in Java objects. It supports both regular Java classes and Java Records, with conditional masking based on runtime inputs and Spring integration.

## 🚀 Features

- ✅ **Annotation-based masking** - Simple `@MaskMe` annotation
- ✅ **Conditional masking** – Mask based on runtime conditions
- ✅ **Spring Integration** – Full Spring Context support with dependency injection
- ✅ **Type-safe** - Comprehensive type conversion system
- ✅ **Framework-agnostic** - Works with any Java project
- ✅ **Thread-safe** - Proper handling of concurrent requests
- ✅ **No modification of originals** – Returns new masked instances
- ✅ **Supports both Classes and Records**
- ✅ **Original Value Manipulation** – Transform original values when the mask is blank
- ✅ **Modular Converter Architecture** – Clean, extensible type conversion
- ✅ **Field-Specific Logic** - Context-aware masking based on field names
- ✅ **Placeholder Support** – Dynamic field referencing with `{fieldName}` syntax

## 🏗️ Project Structure
```text
maskme/
├── src/
│   ├── main/java/com/javamsdt/maskme/
│   │   ├── api/
│   │   │   ├── annotation/
│   │   │   │   └── MaskMe.java
│   │   │   ├── condition/
│   │   │   │   ├── MaskConditionFactory.java
│   │   │   │   ├── MaskMeCondition.java
│   │   │   │   └── MaskMeFrameworkProvider.java
│   │   │   ├── converter/
│   │   │   │   ├── MaskMeConverter.java
│   │   │   │   └── MaskMeConverterRegistry.java
│   │   │   ├── exception/
│   │   │   │   └── MaskMeException.java
│   │   │   ├── processor/
│   │   │   │   └── MaskMeProcessor.java
│   │   │   └── utils/
│   │   │       └── MaskMeFieldAccessUtil.java
│   │   ├── implementation/
│   │   │   ├── condition/
│   │   │   │   ├── AlwaysMaskMeCondition.java
│   │   │   │   └── MaskMeOnInput.java
│   │   │   └── converter/
│   │   │       ├── MaskMeDateTimeMaskMeConverter.java
│   │   │       ├── MaskMeFallbackMaskMeConverter.java
│   │   │       ├── MaskMeNumberMaskMeConverter.java
│   │   │       ├── MaskMePrimitiveMaskMeConverter.java
│   │   │       ├── MaskMeSpecialTypeMaskMeConverter.java
│   │   │       └── MaskMeStringMaskMeConverter.java
│   │   └── MaskMeInitializer.java
│   └── test/java/com/javamsdt/maskme/
│       ├── api/
│       │   ├── condition/
│       │   ├── converter/
│       │   ├── exception/
│       │   ├── processor/
│       │   └── utils/
│       ├── implementation/
│       │   ├── condition/
│       │   └── converter/
│       └── MaskMeInitializerTest.java
├── docs/
│   └── Converter.md
├── .github/
│   └── actions/
│       └── maven.yml
├── target/
├── .gitignore
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── LICENSE.md
├── pom.xml
└── readME.md
```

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
implementation 'com.masking:masking-library:1.0.0'
```
## 📜 License & Commercial Use // TODO" Need some update to fit for everyone

This software is **freely available** under the **GNU Affero General Public License v3.0 (AGPLv3)**.

### What this means for you:
*   ✅ **Individuals, students, and open-source projects** can use, modify, and share this library freely.
*   ✅ **Internal company use** (not distributed or offered as a service) is typically permitted.
*   ⚠️  **The AGPLv3 "copyleft" condition applies:** If you modify this library and offer it **as a service** (SaaS, web API, etc.), you **must publicly release the source code** of your modifications.

### Need a commercial license?

**Commercial licenses include:**
*   Legal permission for closed-source, commercial use.
*   Exemption from the AGPLv3 source code release obligation.
*   Direct support from the maintainer.

**For [commercial licensing](LICENSE.md) inquiries, please contact:**  
**Ahmed Samy**  
📧 serenitydiver@hotmail.com

## 🎯 Core Components

### 1. `@MaskMe` Annotation

```java
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaskMe {
   String DEFAULT_MASK_VALUE = "****";
    Class<? extends MaskCondition>[] conditions();
    String maskValue() default DEFAULT_MASK_VALUE;
}
```

### 2. `MaskMeCondition` Interface

```java
public interface MaskMeCondition {
    boolean shouldMask(Object fieldValue, Object containingObject);
    
    default void setInput(Object input) {
        // Default implementation
    }
}
```

### 3. `MaskMeProcessor` Class

The main processing class that handles masking logic.

## 📖 Basic Usage

### 1. Define Your DTO with `@MaskMe` Annotations

#### For Records:
```java
public record UserDto(
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "1000")
        Long id,
        
        @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "{id}-{genderId}")
        String name,
        
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "{name} it is me")
        String email,
        
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        String password,
        
        @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "{PHONE_MASKED}")
        String phone,
        
        AddressDto address,
        
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "01/01/1800")
        LocalDate birthDate,
        
        String genderId,
        String genderName,
        
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "")
        BigDecimal balance,
        
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "1900-01-01T00:00:00.00Z")
        Instant createdAt
) {}
```

#### For Regular Classes:
```java
public class User {
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "*****")
    private String name;
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class})
    private String email;
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class})
    private LocalDate birthDate;
    
    // Getters and setters
}
```

### 2. Implement Mask Conditions

#### Spring-Managed Condition (Recommended):
```java
@Component
public class MaskMeOnInput implements MaskMeCondition {
    
    @Autowired
    private UserService userService; // Can inject Spring beans
    
    private String input;
    
    @Override
    public void setInput(Object input) {
        if (input instanceof String) {
            this.input = (String) input;
        }
    }
    
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        // Can use injected services
        if (userService != null) {
            // Business logic using service
        }
        return input != null && input.equalsIgnoreCase("maskMe");
    }
}
```

#### Always Mask Condition:
```java
public class AlwaysMaskMeCondition implements MaskMeCondition {
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return true;
    }
}
```

#### Legacy Non-Spring Condition:
```java
public class MaskMeOnInput implements MaskMeCondition {
    
    private String input;
    
    public MaskMeOnInput() {
        this.input = "";
    }
    
    @Override
    public void setInput(Object input) {
        if (input instanceof String) {
            this.input = (String) input;
        }
    }
    
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return input != null && input.equalsIgnoreCase("maskMe");
    }
}
```

#### Phone Masking Condition:
```java
public class MaskPhone implements MaskMeCondition {
    
    private String maskPhoneFlag;
    
    @Override
    public void setInput(Object input) {
        if (input instanceof String) {
            this.maskPhoneFlag = (String) input;
        }
    }
    
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return "YES".equalsIgnoreCase(maskPhoneFlag) || 
               "TRUE".equalsIgnoreCase(maskPhoneFlag);
    }
}
```

### 3. Use in Controller

#### Option A: Using MaskMeInitializer (Recommended)
```java
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    @GetMapping("/masked/{id}")
    public UserDto getMaskedUserById(@PathVariable final Long id,
                                     @RequestHeader("Mask-Input") String maskInput,
                                     @RequestHeader("Mask-Phone") String maskPhone) {
        
        return MaskMeInitializer.mask(
            userMapper.toDto(userService.findUserById(id)),
            MaskMeOnInput.class, maskInput,
            MaskPhone.class, maskPhone
        );
    }
    
    @GetMapping
    public List<UserDto> getUsers(@RequestHeader("Mask-Input") String maskInput) {
        return userService.findUsers().stream()
                .map(user -> MaskMeInitializer.mask(
                    userMapper.toDto(user),
                    MaskMeOnInput.class, maskInput
                ))
                .toList();
    }
}
```

#### Option B: Using MaskMeProcessor Directly, in case you would like more control in finally block
```java
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    private final MaskMeProcessor processor;
    
    @GetMapping("/masked/{id}")
    public UserDto getMaskedUserById(@PathVariable final Long id,
                                     @RequestHeader("Mask-Input") String maskInput,
                                     @RequestHeader("Mask-Phone") String maskPhone) {
        
        try {
            processor.setConditionInput(MaskMeOnInput.class, maskInput);
            processor.setConditionInput(MaskPhone.class, maskPhone);
            return processor.process(userMapper.toDto(userService.findUserById(id)));
        } finally {
            processor.clearInputs();
        }
    }
}
```

### 🎯 Benefits of Using MaskMeInitializer

- ✅ **No Dependency Injection**: No need to inject `MaskMeProcessor`
- ✅ **Automatic Cleanup**: No manual try-finally blocks required
- ✅ **Thread Safety**: Built-in ThreadLocal management
- ✅ **Cleaner Code**: Reduces boilerplate from 15+ lines to 3 lines
- ✅ **Memory Safe**: Automatic ThreadLocal cleanup prevents leaks
- ✅ **Same Functionality**: Maintains all class-to-input mapping capabilities

## 🔧 Advanced Features

### Custom Placeholder Patterns

The library allows you to customize the placeholder pattern used for field references. By default, it uses curly braces `{fieldName}`, but you can define your own pattern.

#### Setting Custom Patterns

```java
// Set a custom pattern at application startup
MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[([^]]+)]"));

// Now use square brackets instead of curly braces
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "[name]@masked.com")
    String email
) {}
```

#### 📋 Complete Bracket Patterns

| Bracket Type       | Pattern         | Java String         | Example Match |
|--------------------|-----------------|---------------------|---------------|
| Curly {}           | `\{([^}]+)}`    | `"\\{([^}]+)\\}"`   | `{content}`   |
| Square []          | `\[([^]]+)]`    | `"\\[([^]]+)]"`     | `[content]`   |
| Parentheses ()     | `\(([^)]+))`    | `"\\(([^)]+)\\)"`   | `(content)`   |
| Angle <>           | `<([^>]+)>`     | `"<([^>]+)>"`       | `<content>`   |
| Double Square [[]] | `\[\[([^]]+)]]` | `"\\[\\[([^]]+)]]"` | `[[content]]` |

#### Pattern Examples

```java
// Square brackets pattern
MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[([^]]+)]"));
// Usage: "[name]@company.com" → "john@company.com"

// Parentheses pattern  
MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\(([^)]+)\\)"));
// Usage: "User: (name), ID: (id)" → "User: john, ID: 123"

// Angle brackets pattern
MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("<([^>]+)>"));
// Usage: "<name>-<age>" → "john-25"

// Double square brackets pattern
MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[\\[([^]]+)]]"));
// Usage: "[[name]]-[[id]]" → "john-123"
```

#### ⚠️ Pattern Safety Guidelines

- **Capturing Group**: Ensure your pattern has exactly one capturing group `()` that captures the field name
- **Escaping**: Properly escape special regex characters (e.g., `\\[` for literal `[`)
- **Testing**: Test your pattern thoroughly to avoid corrupting masked values
- **Reset**: Call `MaskMeFieldAccessUtil.setUserPattern(null)` to reset to default

```java
// ✅ Correct - One capturing group
Pattern.compile("\\{([^}]+)\\}")

// ❌ Incorrect - No capturing group
Pattern.compile("\\{[^}]+\\}")

// ❌ Incorrect - Multiple capturing groups
Pattern.compile("\\{([^}]+)([^}]+)\\}")
```

### Field-Specific Processing

The library includes intelligent field-specific processing:

- **Placeholder support**: Use `{fieldName}` to reference other field values

```java
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "****")
    String name, // Results in "****"
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "{name} it is me")
    String email, // Results in "john@{name} it is me.domain" if the original is "john@company.com"
    
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "{id}-{genderId}")
    String displayName // Results in "123-M" if id=123 and genderId="M"
) {}
```

### Original Value Manipulation

When `maskValue` is blank/empty, converters can manipulate the original field value:

```java
public record FinancialDto(
    @MaskMe(conditions = {SensitiveDataCondition.class}, maskValue = "") // Empty mask value
    BigDecimal amount
) {}
```

**Result**: If `amount = 123.45`, it becomes `100.00` (rounded to nearest 50)

---

## Custom Converter
### 📋 Overview
The Masking Library provides a flexible maskMeConverter system that allows you to **override or extend** default type conversion behavior. You can create custom converters for specific field types or field names, giving you full control over how masked values are generated.

### 🎯 Why Use Custom Converters?
- **Override default behavior** for specific field types
- **Add field-specific logic** based on field names
- **Implement business-specific masking rules**
- **Handle custom data types** not supported by default
- **Priority-based execution** ensures your converters run first

### 🔧 How It Works

```java
public class CustomNumberConverter implements Converter {
    
    @Override
    public boolean canConvert(Class<?> type) {
        return type == BigDecimal.class;
    }
    
    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue) {
        if (value.isBlank() && originalValue instanceof BigDecimal original) {
            // Custom manipulation logic
            return original.multiply(new BigDecimal("0.5")); // Half the value
        }
        return new BigDecimal(value);
    }
}
```

### [🔄 Custom Converter Usage Guide](docs/Converter.md)

🔧 Framework Configuration

* The library provides a framework-agnostic.
* Works with any framework, by registering the framework context to initialize and load the beans.
* Provided example of Spring applications' configuration.
* Implement similar based on the framework you are using.

### Spring Integration with Framework Provider

```java
@Configuration
@RequiredArgsConstructor
public class MaskingConfiguration {

   private final ApplicationContext applicationContext;

   @PostConstruct
   public void registerCustomConverters() {
      registerMaskConditionProvider();
      // Clear Global, to avoid any memory leak from a previous application run.
      MaskMeConverterRegistry.clearGlobal();
      // Register user's custom converters
      MaskMeConverterRegistry.registerGlobal(new CustomStringConverter());
   }

   // Add it to avoid Failed to get bean of type exception,
   // they are pure java, and they belong to the
   // library, when they are used in your application,
   // the context will try to load them, so it will fail,
   // that is why you can declare them as beans or just use your
   // custom conditions   
   @Bean
   public AlwaysMaskMeCondition alwaysMaskMeCondition() {
      return new AlwaysMaskMeCondition();
   }

   // Add it to avoid Failed to get bean of type exception,
   // they are pure java, and they belong to the
   // library, when they are used in your application,
   // the context will try to load them, so it will fail,
   // that is why you can declare them as beans or just use your
   // custom conditions
   @Bean
   public MaskMeOnInput maskMeOnInput() {
      return new MaskMeOnInput();
   }

   public void registerMaskConditionProvider() {
      // One-time registration at startup
      MaskConditionFactory.setFrameworkProvider(new MaskMeFrameworkProvider() {
         @Override
         public <T> T getInstance(Class<T> type) {
            try {
               return applicationContext.getBean(type);
            } catch (Exception e) {
               log.warn("Failed to get bean of type {} from the application context", type.getName(), e);
               throw new MaskMeException("Failed to get bean of type " + type.getName() + " from the application context", e);
            }
         }
      });
   }

   @PreDestroy
   public void destroy() {
      // to avoid any memory leak from the current application run.
      // that way you will avoid any custom register to live in memory
      // due to the live reference from this run      
       MaskMeConverterRegistry.clearGlobal();
   }
}
```

## 🛠 Advanced Usage

### Multiple Conditions
- If any condition meets will mask.

```java
public record SensitiveDataDto(
    @MaskMe(conditions = {AdminOnlyCondition.class, AuditLogCondition.class})
    String secretData,
    
    @MaskMe(conditions = {TimeBasedCondition.class, LocationBasedCondition.class})
    String locationData
) {}
```

### Custom Condition with Complex Logic

```java
public class RoleBasedCondition implements MaskMeCondition {
    
    private UserRole requiredRole;
    
    @Override
    public void setInput(Object input) {
        if (input instanceof UserRole) {
            this.requiredRole = (UserRole) input;
        }
    }
    
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        if (containingObject instanceof UserDto user) {
            return !user.getRoles().contains(requiredRole);
        }
        return true;
    }
}
```

## 📝 Examples

### Example 1: Basic Masking

```java
@RestController
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/user/{id}")
    public UserDto getUser(@PathVariable Long id) {
        UserDto dto = userService.getUserDto(id);
        return MaskMeInitializer.mask(dto);
    }
}

// DTO
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "CONFIDENTIAL")
    String ssn
) {}
```

### Example 2: Conditional Masking with Request Parameters

```java
@RestController
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/user/{id}/conditional")
    public UserDto getConditionalUser(@PathVariable Long id,
                                      @RequestParam boolean maskEmail,
                                      @RequestParam boolean maskPhone) {
        
        UserDto dto = userService.getUserDto(id);
        return MaskMeInitializer.mask(dto,
            EmailMaskCondition.class, maskEmail,
            PhoneMaskCondition.class, maskPhone
        );
    }
}
```

### Example 3: Complex Object Masking

```java
public record OrderDto(
    Long id,
    
    @MaskMe(conditions = {CustomerVisibleCondition.class})
    CustomerDto customer,
    
    @MaskMe(conditions = {PriceMaskCondition.class})
    BigDecimal totalPrice,
    
    List<@MaskMe(conditions = {ProductMaskCondition.class}) ProductDto> products // needs validation.
) {}
```

### Example 4: Nested Object Masking

The library automatically processes nested objects and applies masking to any fields with `@MaskMe` annotations:

```java
public class User {
    private String name;
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "****")
    private String ssn;
    
    private Address address; // Nested object - will be processed automatically
    
    // getters and setters
}

public class Address {
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "***")
    private String street;
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "00000")
    private String zipCode;
    
    private String city; // No masking annotation - remains unchanged
    
    // getters and setters
}

// Usage
User user = userService.getUser(1L);
User maskedUser = MaskMeInitializer.mask(user, MaskMeOnInput.class, "maskMe");
// Both user.ssn and user.address.street, user.address.zipCode will be masked
```

**For Records:**
```java
public record UserDto(
    String name,
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "****")
    String ssn,
    
    AddressDto address // Nested record - processed automatically
) {}

public record AddressDto(
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "***")
    String street,
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "00000")
    String zipCode,
    
    String city // No annotation - unchanged
) {}
```

## ⚠️ Important Notes

### 1. Thread Safety
The library uses `ThreadLocal` for condition inputs, making it thread-safe for concurrent requests.

### 2. Memory Management
Always use `try-finally` to clear inputs:

```java
try {
    processor.setConditionInput(AlwaysMaskMeCondition.class, input);
    return processor.process(dto);
} finally {
    processor.clearInputs();
}
```

### 3. Record Support
For Java Records, annotations must be placed on the record components:

```java
// ✓ Correct
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class})
    String email
) {}

// ✗ Incorrect - won't work
public record UserDto(String email) {
    @MaskMe(conditions = {AlwaysMaskMeCondition.class})
    public String email() {
        return email;
    }
}
```

### 4. Type Conversion

The library uses a modular maskMeConverter system that automatically converts mask values to appropriate types:

| Field Type     | Mask Value      | Result                     | Converter Used       |
|----------------|-----------------|----------------------------|----------------------|
| `String`       | `"***"`         | `"***"`                    | PrimitiveConverter   |
| `LocalDate`    | `"1900-01-01"`  | `LocalDate.of(1900, 1, 1)` | DateTimeConverter    |
| `Integer`      | `"0"`           | `0`                        | NumberConverter      |
| `BigDecimal`   | `""` (blank)    | `0`                        | NumberConverter      |
| `UUID`         | `"uuid-string"` | `UUID.fromString(...)`     | SpecialTypeConverter |
| Custom Object  | Any             | `null` or reflection       | FallbackConverter    |

### 5. Supported Types by the default.

#### NumberConverter
- All numeric primitives and wrappers (byte, int, long, float, double)
- BigDecimal, BigInteger

#### DateTimeConverter  
- LocalDate, LocalDateTime, LocalTime
- Instant, ZonedDateTime, OffsetDateTime
- Year, YearMonth, MonthDay
- Legacy java.util.Date, java.sql types

#### SpecialTypeConverter
- UUID
- File, Path
- Enums (case-insensitive)

#### PrimitiveConverter
- String, Character, Boolean
- Handles primitive and wrapper types

## 🧪 Testing

### Unit Test Example

```java
@SpringBootTest
class MaskingTest {
    
    @Test
    public void testMaskingWithInput() {
        // Given
        UserDto original = new UserDto(1L, "John Doe", "john@email.com");
        
        // When
        UserDto masked = MaskMeInitializer.mask(original, MaskOnInput.class, "MaskMe");
        
        // Then
        assertNotEquals(original, masked);
        assertEquals("[id]-[genderId]", masked.name());
        assertEquals("john@email.com", masked.email());
    }
}
```

### Integration Test Example

```java
@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testMaskedEndpoint() throws Exception {
        mockMvc.perform(get("/users/masked/1")
                .header("Mask-Input", "MaskMe")
                .header("Mask-Phone", "YES"))
                .andExpect(status().isOk())
                .andExpected(jsonPath("$.name").value("[id]-[genderId]"))
                .andExpected(jsonPath("$.phone").value("[PHONE_MASKED]"));
    }
}
```

## 🔍 Troubleshooting

### Common Issues

1. **Type conversion errors**
    - Provide valid mask values for the field type
    - For custom objects, consider returning `null`

2. **Memory leaks**
    - Use MaskMeInitializer for automatic cleanup
    - Or always use `clearInputs()` in finally block when using MaskMeProcessor directly
3. **Exception**
      - NoSuchBeanDefinitionException (AlwaysMaskMeCondition and/or MaskMeOnInput).
        - You can ignore the exception because the library is pure java and those beans will not be registered in the context by default.
        - You can declare them as beans in your configuration.
        - ```java
              @Bean
              public AlwaysMaskMeCondition alwaysMaskMeCondition() {
                  return new AlwaysMaskMeCondition();
              }

             @Bean
             public MaskMeOnInput maskMeOnInput() {
                return new MaskMeOnInput();
             }
          ```

## 📊 Performance Considerations

- **No caching**: The library doesn't cache reflection results to avoid memory leaks
- **Lightweight**: Minimal overhead for processing
- **Thread-local storage**: Condition inputs are stored per thread

## 📊 Performance & Best Practices

### Performance Optimizations

- **Switch Expressions**: Modern Java syntax for efficient type matching
- **Chain of Responsibility**: Early exit when maskMeConverter found
- **ThreadLocal Management**: Proper cleanup prevents memory leaks

### Best Practices

1. **Use Spring Components**: Prefer `@Component` conditions for dependency injection or similar based on the framework.
2. **Clear Inputs**: Always use try-finally blocks to clear ThreadLocal inputs
3. **Blank Mask Values**: Use empty strings to trigger original value manipulation
4. **Type Safety**: Leverage the maskMeConverter system for automatic type conversion

```java
// ✅ Good - Using MaskMeInitializer (Recommended)
@GetMapping("/users")
public List<UserDto> getUsers(@RequestHeader("MaskMe-Input") String input) {
    return users.stream()
        .map(user -> MaskMeInitializer.mask(user, MaskOnInput.class, input))
        .toList();
}

// ✅ Good - Manual processor with proper cleanup
@GetMapping("/users")
public List<UserDto> getUsers(@RequestHeader("MaskMe-Input") String input) {
    try {
        processor.setConditionInput(MaskOnInput.class, input);
        return users.stream().map(processor::process).toList();
    } finally {
        processor.clearInputs(); // Always clear
    }
}
```

## 📝 Changelog

### v1.0.0
- ✨ Basic annotation-based masking, `@MaskMe` annotation.
- ✨ Record and class support
- ✨ ThreadLocal condition inputs
- ✨ **Spring or other framework Integration**: Full ApplicationContext support
- ✨ **Modular Converters**: Specialized maskMeConverter architecture
- ✨ **Original Value Manipulation**: Transform values when the mask is blank
- ✨ **Switch Expressions**: Modern Java syntax
- ✨ **Type Support**: Common type conversion
- ✨ **Field-Specific Processing**: Context-aware masking based on field names
- ✨ **Placeholder Support**: Dynamic field referencing with `{fieldName}`
- ✨ **Comprehensive Test Coverage**: Full test suite for all components

## 📄 License

This software is **freely available** under the **GNU Affero General Public License v3.0 (AGPLv3)**.

---
**Happy Masking! 🔒**
