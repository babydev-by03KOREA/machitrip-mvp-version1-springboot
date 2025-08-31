package com.machitrip.mvp.v1.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;

@Configuration
@Profile("local")
@PropertySources({
        @PropertySource("classpath:properties/env.properties")
})
public class PropertyConfig {
}
