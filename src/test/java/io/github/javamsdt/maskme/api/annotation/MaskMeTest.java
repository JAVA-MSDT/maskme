package io.github.javamsdt.maskme.api.annotation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MaskMeTest {

    @Test
    void testDefaultMaskValue() {
        assertThat(MaskMe.DEFAULT_MASK_VALUE).isEqualTo("****");
    }
}