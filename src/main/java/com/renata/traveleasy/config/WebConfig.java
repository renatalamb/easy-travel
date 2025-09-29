package com.renata.traveleasy.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {
    // This class can be empty.
    // The @EnableWebMvc annotation is sufficient to enable the correct Spring
    // configuration for web applications and APIs.
}