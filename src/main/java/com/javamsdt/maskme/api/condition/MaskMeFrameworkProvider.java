/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.api.condition;


/**
 * Functional interface for framework dependency injection support.
 * Provides a bridge between the masking library and various dependency injection frameworks
 * such as Spring, Quarkus, CDI, or other IoC containers.
 * 
 * <p>This interface allows the masking library to leverage framework-managed beans
 * for MaskMeCondition instances, enabling dependency injection capabilities while
 * maintaining framework independence.
 * 
 * <p>Implementation examples:
 * <pre>{@code
 * // Spring Framework implementation
 * public class SpringFrameworkProvider implements MaskMeFrameworkProvider {
 *     private final ApplicationContext context;
 *     
 *     @Override
 *     public <T> T getInstance(Class<T> type) {
 *         return context.getBean(type);
 *     }
 * }
 * 
 * // Quarkus CDI implementation
 * public class QuarkusFrameworkProvider implements MaskMeFrameworkProvider {
 *     @Override
 *     public <T> T getInstance(Class<T> type) {
 *         return CDI.current().select(type).get();
 *     }
 * }
 * }</pre>
 * 
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
@FunctionalInterface
public interface MaskMeFrameworkProvider {
    /**
     * Creates or retrieves a managed instance of the specified class type.
     * This method is called by the MaskConditionFactory to get condition instances
     * that may have dependencies injected by the underlying framework.
     * 
     * <p>The implementation should:
     * <ul>
     *   <li>Return a framework-managed instance if available</li>
     *   <li>Return null if the type is not managed by the framework</li>
     *   <li>Throw an exception if the framework is unavailable</li>
     * </ul>
     * 
     * <p>Use cases:
     * - Retrieve Spring beans with @Autowired dependencies
     * - Get CDI managed beans with @Inject dependencies
     * - Access Quarkus application-scoped instances
     * - Obtain framework-configured condition instances
     * 
     * @param <T> the type of instance to create or retrieve
     * @param type the class type to instantiate or retrieve
     * @return framework-managed instance or null if not available
     * @throws RuntimeException if framework context is unavailable or instance creation fails
     */
    <T> T getInstance(Class<T> type);

}
