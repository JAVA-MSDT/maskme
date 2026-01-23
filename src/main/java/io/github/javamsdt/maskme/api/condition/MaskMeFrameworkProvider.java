/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.condition;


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
 * @Configuration
 * @RequiredArgsConstructor
 * @Slf4j
 * public class MaskingConfiguration {
 *
 *     private final ApplicationContext applicationContext;
 *
 *     @PostConstruct
 *     public void registerCustomConverters() {
 *         registerMaskConditionProvider();
 *         // Clear Global, to avoid any memory leak from previous application run.
 *         MaskMeConverterRegistry.clearGlobal();
 *         // Register user's custom converters
 *         MaskMeConverterRegistry.registerGlobal(new CustomStringConverter());
 *     }
 *
 *     @Bean
 *     public MaskMeProcessor maskProcessor() {
 *         return new MaskMeProcessor();
 *     }
 *
 *     // Add it to avoid Failed to get bean of type exception,
 *     // they are pure java and they are belonging to the,
 *     // library, when they are used in your application,
 *     // the context will try load them, so it will fail,
 *     // that is why you can declare them as beans or just use your
 *     // custom conditions
 *     @Bean
 *     public AlwaysMaskMeCondition alwaysMaskMeCondition() {
 *         return new AlwaysMaskMeCondition();
 *     }
 *
 *     // Add it to avoid Failed to get bean of type exception,
 *     // they are pure java and they are belonging to the,
 *     // library, when they are used in your application,
 *     // the context will try load them, so it will fail,
 *     // that is why you can declare them as beans or just use your
 *     // custom conditions
 *     @Bean
 *     public MaskMeOnInput maskMeOnInput() {
 *         return new MaskMeOnInput();
 *     }
 *
 *     public void registerMaskConditionProvider() {
 *         // One-time registration at startup
 *         MaskMeConditionFactory.setFrameworkProvider(new MaskMeFrameworkProvider() {
 *             @Override
 *             public <T> T getInstance(Class<T> type) {
 *                 try {
 *                     return applicationContext.getBean(type);
 *                 } catch (Exception e) {
 *                     log.warn("Failed to get bean of type {} from the application context", type.getName(), e);
 *                     throw new MaskMeException("Failed to get bean of type " + type.getName()
 *                     + " from the application context", e);
 *                 }
 *             }
 *        });
 *     }
 *
 *     @PreDestroy
 *     public void destroy() {
 *         // to avoid any memory leak from the current application run.
 *         // that way you will avoid any custom register to live in memory
 *         // due to the live refrence from the this run
 *         MaskMeConverterRegistry.clearGlobal();
 *     }
 * }
 * // Do the same for other fameworks.
 * // this way you can declare any CustomMaskCondition as bean
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
@FunctionalInterface
public interface MaskMeFrameworkProvider {
    /**
     * Creates or retrieves a managed instance of the specified class type.
     * This method is called by the MaskMeConditionFactory to get condition instances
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
     * @param <T>  the type of instance to create or retrieve
     * @param type the class type to instantiate or retrieve
     * @return framework-managed instance or null if not available
     * @throws RuntimeException if framework context is unavailable or instance creation fails
     */
    <T> T getInstance(Class<T> type);

}
