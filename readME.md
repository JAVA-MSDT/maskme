# MaskMe - Field Masking Library

## 📋 Overview

MaskMe is a modern, annotation-based Java library for dynamically masking sensitive data in objects. It supports both regular Java classes and Java Records, with conditional masking based on runtime inputs and framework integration.

## 🚀 Key Features

- ✅ **Annotation-based masking** - Simple `@MaskMe` annotation
- ✅ **Conditional masking** – Mask based on runtime conditions
- ✅ **Multiple masking conditions** - If any condition meets, field will be masked
- ✅ **Custom masking conditions** - Implement your own business logic
- ✅ **Custom converters** - Override default type conversion behavior
- ✅ **Custom input field regex** - Define your own placeholder patterns
- ✅ **Framework-agnostic** - Works with any Java project (Spring, Quarkus, etc.)
- ✅ **Thread-safe** - Proper handling of concurrent requests
- ✅ **Supports both Classes and Records**
- ✅ **Masking subclasses** - Automatically processes nested objects
- ✅ **Field referencing** – Dynamic field referencing with `{fieldName}` syntax
- ✅ **Type-safe** - Comprehensive type conversion system
- ✅ **No modification of originals** – Returns new masked instances
- ✅ **Flexibility** - Adapt to your specific use cases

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

## 🚀 Quick Start Guide

### Step 1: Annotate Your Data Classes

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
        
        AddressDto address, // Nested objects are processed automatically
        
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

### Step 2: Create Masking Conditions

#### Always Mask Condition:
```java
public class AlwaysMaskMeCondition implements MaskMeCondition {
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return true;
    }
}
```

#### Conditional Masking Based on Input:
```java
@Component // Spring-managed for dependency injection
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
        // Can use injected services for business logic
        if (userService != null) {
            System.out.println("Do something here :)");
            // Your business logic here
        }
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

### Step 3: Use in Your Application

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

#### Option B: Using MaskMeProcessor Directly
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
            processor.clearInputs(); // Always clear to prevent memory leaks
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

## 🔧 Advanced Usage

### Multiple Masking Conditions

If any condition meets, the field will be masked:

```java
public record SensitiveDataDto(
    @MaskMe(conditions = {AdminOnlyCondition.class, AuditLogCondition.class})
    String secretData,
    
    @MaskMe(conditions = {TimeBasedCondition.class, LocationBasedCondition.class})
    String locationData
) {}
```

### Custom Masking Conditions

Create complex business logic for masking:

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

### Field Referencing with Placeholders

Use `{fieldName}` to reference other field values:

```java
public record UserDto(
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "****")
    String name, // Results in "****"
    
    @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "{name}@masked.com")
    String email, // Results in "john@masked.com" if original name is "john"
    
    @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "{id}-{genderId}")
    String displayName // Results in "123-M" if id=123 and genderId="M"
) {}
```

### Custom Input Field Regex Patterns

Customize the placeholder pattern used for field references:

```java
// Set a custom pattern at application startup

import com.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;

class StartupConfiguration {
    public void setupOnceOnStartup() {
        MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[([^]]+)]"));
    }
}
// Now use square brackets instead of curly braces
public record UserDto(
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "[name]@masked.com")
        String email
) {
}
```

#### Available Bracket Patterns

| Bracket Type       | Pattern            | Java String             | Example Match |
|--------------------|--------------------|-------------------------|---------------|
| Curly {}           | `\\{([^}]+)\\}`    | `"\\\\{([^}]+)\\\\}"`   | `{content}`   |
| Square []          | `\\[([^]]+)]`      | `"\\\\[([^]]+)]"`       | `[content]`   |
| Parentheses ()     | `\\(([^)]+)\\)`    | `"\\\\(([^)]+)\\\\)"`   | `(content)`   |
| Angle <>           | `<([^>]+)>`        | `"<([^>]+)>"`           | `<content>`   |
| Double Square [[]] | `\\[\\[([^]]+)]]`  | `"\\\\[\\\\[([^]]+)]]"` | `[[content]]` |

### Nested Object Masking

The library automatically processes nested objects:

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

// Usage
UserDto user = userService.getUser(1L);
UserDto maskedUser = MaskMeInitializer.mask(user, MaskMeOnInput.class, "maskMe");
// Both user.ssn and user.address.street, user.address.zipCode will be masked
```

### Custom Converters

Override default type conversion behavior:

```java
public class CustomEmailConverter implements Converter {
    
    @Override
    public int getPriority() {
        return 10; // Higher priority than defaults (0)
    }
    
    @Override
    public boolean canConvert(Class<?> type) {
        return type == String.class;
    }
    
    @Override
    public Object convert(String maskValue, Class<?> targetType,
                         Object originalValue, Object containingObject,
                         String fieldName) {
        
        // Process field references like {name}
        String processedValue = MaskMeFieldAccessUtil
            .getMaskedValueFromAnotherFieldOrMaskedValue(maskValue, containingObject);
        
        // Custom email masking logic
        if (fieldName.contains("email") && originalValue instanceof String email) {
            if (email.contains("@")) {
                String[] parts = email.split("@");
                return parts[0].charAt(0) + "***@" + parts[1];
            }
        }
        
        return processedValue.isEmpty() ? "[EMAIL PROTECTED]" : processedValue;
    }
}
```

For detailed converter usage, see [Custom Converter Guide](docs/Converter.md).

## 🔧 Framework Configuration

### Spring Integration

```java
@Configuration
@RequiredArgsConstructor
public class MaskingConfiguration {

    private final ApplicationContext applicationContext;

    @PostConstruct
    public void registerCustomConverters() {
        registerMaskConditionProvider();
        // Clear Global to avoid memory leaks
        MaskMeConverterRegistry.clearGlobal();
        // Register custom converters
        MaskMeConverterRegistry.registerGlobal(new CustomEmailConverter());
    }

    @Bean
    public AlwaysMaskMeCondition alwaysMaskMeCondition() {
        return new AlwaysMaskMeCondition();
    }

    @Bean
    public MaskMeOnInput maskMeOnInput() {
        return new MaskMeOnInput();
    }

    public void registerMaskConditionProvider() {
        MaskConditionFactory.setFrameworkProvider(new MaskMeFrameworkProvider() {
            @Override
            public <T> T getInstance(Class<T> type) {
                try {
                    return applicationContext.getBean(type);
                } catch (Exception e) {
                    log.warn("Failed to get bean of type {} from application context", 
                        type.getName(), e);
                    throw new MaskMeException("Failed to get bean of type " + 
                        type.getName() + " from application context", e);
                }
            }
        });
    }

    @PreDestroy
    public void destroy() {
        MaskMeConverterRegistry.clearGlobal();
    }
}
```

### Other Frameworks

The library is framework-agnostic. Implement similar configuration based on your framework by registering the framework context to initialize and load beans.

## 📝 Usage Examples

### Example 1: Basic Masking

```java
@RestController
public class UserController {
    
    private final UserService userService;
    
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
    
    List<ProductDto> products // Nested objects processed automatically
) {}
```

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
        assertEquals("1-null", masked.name()); // {id}-{genderId} pattern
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
                .andExpected(jsonPath("$.name").value("1-null"))
                .andExpected(jsonPath("$.phone").value("{PHONE_MASKED}"));
    }
}
```

## ⚠️ Important Notes

### Thread Safety
The library uses `ThreadLocal` for condition inputs, making it thread-safe for concurrent requests.

### Memory Management
Always use `try-finally` to clear inputs when using MaskMeProcessor directly:

```java
@RestController
public class UserController {

    @GetMapping("/user/{id}")
    public UserDto getConditionalUser(@PathVariable Long id) {
        try {
            processor.setConditionInput(AlwaysMaskMeCondition.class, input);
            return processor.process(dto);
        } finally {
            processor.clearInputs();
        }
    }
}
```

### Record Support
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

### Supported Types

The library automatically converts mask values to appropriate types:

| Field Type     | Mask Value      | Result                     |
|----------------|-----------------|----------------------------|
| `String`       | `"***"`         | `"***"`                    |
| `LocalDate`    | `"1900-01-01"`  | `LocalDate.of(1900, 1, 1)` |
| `Integer`      | `"0"`           | `0`                        |
| `BigDecimal`   | `""` (blank)    | `0`                        |
| `UUID`         | `"uuid-string"` | `UUID.fromString(...)`     |
| Custom Object  | Any             | `null` or reflection       |

#### Supported Types by Default:

- **Numbers**: All numeric primitives, wrappers, BigDecimal, BigInteger
- **Dates**: LocalDate, LocalDateTime, Instant, ZonedDateTime, etc.
- **Special**: UUID, File, Path, Enums
- **Primitives**: String, Character, Boolean

## 🔍 Troubleshooting

### Common Issues

1. **Type conversion errors**
   - Provide valid mask values for the field type
   - For custom objects, consider returning `null`

2. **Memory leaks**
   - Use MaskMeInitializer for automatic cleanup
   - Or always use `clearInputs()` in finally block

3. **NoSuchBeanDefinitionException**
   - Declare AlwaysMaskMeCondition and MaskMeOnInput as beans in your configuration
   ```java
   @Bean
   public AlwaysMaskMeCondition alwaysMaskMeCondition() {
       return new AlwaysMaskMeCondition();
   }

   @Bean
   public MaskMeOnInput maskMeOnInput() {
       return new MaskMeOnInput();
   }
   ```

## 📊 Performance & Best Practices

### Best Practices

1. **Use Spring Components**: Prefer `@Component` conditions for dependency injection
2. **Clear Inputs**: Always use try-finally blocks to clear ThreadLocal inputs
3. **Blank Mask Values**: Use empty strings to trigger original value manipulation
4. **Type Safety**: Leverage the converter system for automatic type conversion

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

## 📄 License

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

---

## 📚 Additional Resources

- [Custom Converter Usage Guide](docs/Converter.md) - Detailed guide on creating and using custom converters
- [Library Internal Architecture](docs/library-internal-architecture.md) - Technical details about the library's internal structure

---

**Happy Masking! 🔒**