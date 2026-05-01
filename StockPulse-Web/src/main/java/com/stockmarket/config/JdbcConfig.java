package com.stockmarket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * JdbcConfig — registers a JdbcTemplate bean for direct JDBC access.
 *
 * Spring Boot auto-configures the DataSource from application.properties
 * (MySQL in this case). We just expose a JdbcTemplate on top of it so
 * any @Repository can inject it directly.
 */
@Configuration
public class JdbcConfig {

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
