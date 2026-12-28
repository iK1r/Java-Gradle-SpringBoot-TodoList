package com.example.todolist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import javax.sql.DataSource;

@Configuration
@Profile("jdbc")
public class JdbcSecurityConfig {

    @Bean
    public JdbcUserDetailsManager jdbcUserDetailsManager(
            DataSource dataSource) {

        return new JdbcUserDetailsManager(dataSource);
    }
}