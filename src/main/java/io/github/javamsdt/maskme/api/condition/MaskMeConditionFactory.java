/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.condition;


import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Factory for creating MaskMeCondition instances with optional framework support.
 * Supports dependency injection for a single framework while maintaining
 * pure Java fallback for standalone applications.
 *
 * <p>Usage pattern:
 * - Framework apps: Register your framework provider once at startup
 * - Pure Java apps: Nothing to do - reflection works automatically
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeConditionFactory {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeConditionFactory.class);

    // Single framework provider (null for pure Java)
    private static final AtomicReference<MaskMeFrameworkProvider> maskMeFrameworkProvider = new AtomicReference<>();

    private MaskMeConditionFactory() {
        throw new MaskMeException("MaskMeConditionFactory is not to be initialized");
    }

    /**
     * Registers your framework's provider for dependency injection support.
     * Call this once at application startup if using Spring, Quarkus, etc.
     *
     * @param provider your framework's provider implementation
     */
    public static void setFrameworkProvider(MaskMeFrameworkProvider provider) {
        logger.info(() -> "Setting framework provider!");
        maskMeFrameworkProvider.set(provider);
    }

    /**
     * Removes the framework provider (falls back to pure Java).
     * Useful for testing or framework switching scenarios.
     */
    public static void clearFrameworkProvider() {
        maskMeFrameworkProvider.set(null);
    }


    /**
     * Gets the current framework provider name (or "Pure-Java").
     */
    public static String getCurrentProvider() {
        MaskMeFrameworkProvider provider = maskMeFrameworkProvider.get();
        return provider != null ? provider.getClass().getSimpleName() : "Pure-Java";
    }

    /**
     * Creates a MaskMeCondition instance using framework context or reflection.
     * Prioritizes framework-managed beans for dependency injection support,
     * with automatic fallback to direct instantiation.
     *
     * <p>Creation strategy:
     * 1. Try the framework provided if available
     * 2. Fall back to reflection-based constructor invocation
     * 3. Throw MaskMeException if both approaches fail
     *
     * @param <T>            the specific MaskMeCondition type
     * @param conditionClass the condition class to instantiate
     * @return new condition instance
     * @throws MaskMeException if the condition cannot be created
     */
    public static <T extends MaskMeCondition> T createCondition(Class<T> conditionClass) {
        logger.debug(() -> "Creating condition: " + conditionClass.getSimpleName());

        MaskMeFrameworkProvider provider = maskMeFrameworkProvider.get();
        if (provider != null) {
            try {
                T instance = provider.getInstance(conditionClass);
                if (instance != null) {
                    logger.debug(() -> "Created via framework: " + conditionClass.getSimpleName());
                    return instance;
                }
                logger.debug(() -> "Framework provider returned null, falling back to reflection");
            } catch (Exception e) {
                logger.warn(() -> "Framework provider failed for " + conditionClass.getSimpleName() + ": " + e.getMessage());
            }
        }

        return getConditionUsingReflection(conditionClass);
    }

    /**
     * Creates a condition instance using reflection as a fallback mechanism.
     * Used when no framework provider is available or framework provider fails.
     *
     * @param <T>            the specific MaskMeCondition type
     * @param conditionClass the condition class to instantiate
     * @return new condition instance created via reflection
     * @throws MaskMeException if reflection-based instantiation fails
     */
    private static <T extends MaskMeCondition> T getConditionUsingReflection(Class<T> conditionClass) {
        logger.debug(() -> "Using reflection for: " + conditionClass.getSimpleName());
        try {
            T instance = conditionClass.getDeclaredConstructor().newInstance();
            logger.debug(() -> "Created via reflection: " + conditionClass.getSimpleName());
            return instance;
        } catch (Exception e) {
            logger.error(() -> "Reflection failed for " + conditionClass.getSimpleName() + ": " + e.getMessage());
            throw new MaskMeException("Failed to create condition: " + conditionClass.getName(), e);
        }
    }
}