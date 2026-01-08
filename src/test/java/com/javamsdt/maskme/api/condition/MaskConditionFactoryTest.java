package com.javamsdt.maskme.api.condition;

import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaskConditionFactoryTest {

    @BeforeEach
    void setup() {
        // Enable logging to trigger lambda methods
        MaskMeLogger.enable(Level.FINE);
    }

    @AfterEach
    void cleanup() {
        MaskConditionFactory.clearFrameworkProvider();
        MaskMeLogger.disable();
    }

    @Test
    void testConstructorThrowsException() {
        assertThrows(MaskMeException.class, () -> {
            try {
                java.lang.reflect.Constructor<MaskConditionFactory> constructor = 
                    MaskConditionFactory.class.getDeclaredConstructor();
                constructor.setAccessible(true);
                constructor.newInstance();
            } catch (Exception e) {
                if (e.getCause() instanceof MaskMeException) {
                    throw (MaskMeException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testGetCurrentProviderWithoutProvider() {
        MaskConditionFactory.clearFrameworkProvider();
        assertThat(MaskConditionFactory.getCurrentProvider()).isEqualTo("Pure-Java");
    }

    @Test
    void testSetFrameworkProvider() {
        TestFrameworkProvider provider = new TestFrameworkProvider();
        MaskConditionFactory.setFrameworkProvider(provider);
        assertThat(MaskConditionFactory.getCurrentProvider()).isEqualTo("TestFrameworkProvider");
    }

    @Test
    void testSetFrameworkProviderWithNull() {
        MaskConditionFactory.setFrameworkProvider(null);
        assertThat(MaskConditionFactory.getCurrentProvider()).isEqualTo("Pure-Java");
    }

    @Test
    void testCreateConditionWithReflection() {
        MaskConditionFactory.clearFrameworkProvider();
        AlwaysMaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);
        assertThat(condition).isNotNull();
        assertThat(condition.shouldMask("test", new Object())).isTrue();
    }

    @Test
    void testCreateConditionWithFrameworkProvider() {
        TestFrameworkProvider provider = new TestFrameworkProvider();
        MaskConditionFactory.setFrameworkProvider(provider);
        
        AlwaysMaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);
        assertThat(condition).isNotNull();
        assertThat(provider.wasGetInstanceCalled()).isTrue();
    }

    @Test
    void testCreateConditionWithFrameworkProviderReturningNull() {
        TestFrameworkProvider provider = new TestFrameworkProvider();
        provider.setReturnNull(true);
        MaskConditionFactory.setFrameworkProvider(provider);
        
        AlwaysMaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);
        assertThat(condition).isNotNull();
        assertThat(provider.wasGetInstanceCalled()).isTrue();
    }

    @Test
    void testCreateConditionWithFrameworkProviderThrowingException() {
        TestFrameworkProvider provider = new TestFrameworkProvider();
        provider.setThrowException(true);
        MaskConditionFactory.setFrameworkProvider(provider);
        
        AlwaysMaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);
        assertThat(condition).isNotNull();
        assertThat(provider.wasGetInstanceCalled()).isTrue();
    }

    @Test
    void testCreateConditionWithInvalidClass() {
        MaskConditionFactory.clearFrameworkProvider();
        assertThrows(MaskMeException.class, () -> {
            MaskConditionFactory.createCondition(InvalidCondition.class);
        });
    }

    private static class TestFrameworkProvider implements MaskMeFrameworkProvider {
        private boolean getInstanceCalled = false;
        private boolean returnNull = false;
        private boolean throwException = false;

        @Override
        public <T> T getInstance(Class<T> type) {
            getInstanceCalled = true;
            if (throwException) {
                throw new RuntimeException("Framework provider error");
            }
            if (returnNull) {
                return null;
            }
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public boolean wasGetInstanceCalled() {
            return getInstanceCalled;
        }

        public void setReturnNull(boolean returnNull) {
            this.returnNull = returnNull;
        }

        public void setThrowException(boolean throwException) {
            this.throwException = throwException;
        }
    }

    private static class InvalidCondition implements MaskMeCondition {
        private InvalidCondition() {
            throw new RuntimeException("Cannot instantiate");
        }

        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return false;
        }
    }
}