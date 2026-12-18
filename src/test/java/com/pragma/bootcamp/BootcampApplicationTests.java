package com.pragma.bootcamp;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BootcampApplicationTests {

    @Test
    void applicationClassExists() {
        assertThat(BootcampApplication.class).isNotNull();
    }
}
