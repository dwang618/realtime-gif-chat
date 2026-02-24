package com.umee.chat.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationCoreConfig {

    @Bean
    public Clock applicationClock() {
        return Clock.systemUTC();
    }
}
