package com.companyd.studentfeedback.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Provides the clock used for "today", so tests can fix the date. */
@Configuration
public class ClockConfig {

    /**
     * System clock in Sri Lanka time.
     *
     * @return the clock
     */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Colombo"));
    }
}
