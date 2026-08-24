package com.dataanalystagent.config;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class ReadOnlyDataSourceConfig {

    @Bean
    @ConfigurationProperties("app.datasource.readonly")
    public DataSource readOnlyDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate readOnlyJdbcTemplate(DataSource readOnlyDataSource) {
        return new JdbcTemplate(readOnlyDataSource);
    }
}
