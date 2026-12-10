package com.example.registration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
public class CourseRegistrationConfiguration {
    @Bean
    public CourseOffering courseOffering() {
        return new CourseOffering("CS101", 2, Set.of("CS100"));
    }

    @Bean
    public CourseRegistrationService courseRegistrationService(CourseOffering courseOffering) {
        return new CourseRegistrationService(courseOffering);
    }
}
