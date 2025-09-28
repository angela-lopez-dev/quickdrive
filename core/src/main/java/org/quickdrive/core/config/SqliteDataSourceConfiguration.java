package org.quickdrive.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(name = "spring.datasource.driver-class-name", havingValue ="org.sqlite.JDBC" )
@Slf4j
public class SqliteDataSourceConfiguration {

    private Environment env;

    @Autowired
    public SqliteDataSourceConfiguration(Environment env) {
        this.env = env;
    }

    @Bean
    public DataSource sqliteDataSource() {

        String url = env.getProperty("spring.datasource.url");
        String username = env.getProperty("spring.datasource.username");
        String password = env.getProperty("spring.datasource.password");
        String  driverClassName = env.getProperty("spring.datasource.driver-class-name");
        String defaultPassword = env.getProperty("quickdrive.database.default_password");
        if(url == null || username == null || password == null) {
            throw new IllegalStateException("No Datasource bean is present in the application context but fallback Sqlite configuration failed : one or more required properties are null among url, username, password.");
        }
        if(password.equals(defaultPassword)) {
            log.warn("Default password in use, do not use in production");
        }

        DataSource dataSource = DataSourceBuilder.create().url(url).username(username).password(password).driverClassName(driverClassName).build();
        return dataSource;
    }
}
