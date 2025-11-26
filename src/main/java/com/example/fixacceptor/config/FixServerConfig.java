package com.example.fixacceptor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "fix")
@Getter
@Setter
public class FixServerConfig {
    private String configFile;
    private String dataFile;
}

