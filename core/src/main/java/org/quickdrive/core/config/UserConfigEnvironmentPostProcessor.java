package org.quickdrive.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class UserConfigEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private void configureDatabase(QuickdriveConfig.DatabaseConfig databaseConfig, Map<String, Object> outputProperties){

        if(databaseConfig == null){
            log.info("No external database configuration found, falling back to default embedded database");
            return;
        }
        if(databaseConfig.getType() == null || databaseConfig.getUrl() == null || databaseConfig.getUsername() == null || databaseConfig.getPassword() == null){
            throw new IllegalStateException("Unable to consume external database configuration : one or more properties are missing among type, url, username, password.");
        }

        outputProperties.put("spring.jpa.database-platform", "");
        outputProperties.put("spring.jpa.properties.hibernate.dialect", "");

        String driverClassName = switch (databaseConfig.getType()){
            case "postgresql" -> "org.postgresql.Driver";
            default -> {
                throw new IllegalStateException("Unable to consume external database configuration : database type not supported: " + databaseConfig.getType());
            }
        };
        outputProperties.put("spring.datasource.driver-class-name", driverClassName);

        outputProperties.put("spring.datasource.url", databaseConfig.getUrl());
        outputProperties.put("spring.datasource.username", databaseConfig.getUsername());
        outputProperties.put("spring.datasource.password", databaseConfig.getPassword());
        if(databaseConfig.getSchema() != null){
            outputProperties.put("quickdrive.db.schema", databaseConfig.getSchema());
        }

    }



    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String configLocation = environment.getProperty("quickdrive.config.file");
        Yaml yaml = new Yaml(new Constructor(QuickdriveConfig.class, new LoaderOptions()));
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(configLocation);
        QuickdriveConfig config = yaml.load(inputStream);
        if(config == null){
            return;
        }
        Map<String, Object> outputProperties = new HashMap<>();

        configureDatabase( config.getDatabase(), outputProperties);

        MapPropertySource outputPropertySource = new MapPropertySource("USER_DEFINED_PROPERTY_SOURCE", outputProperties);

        environment.getPropertySources().addFirst(outputPropertySource);
    }

}
