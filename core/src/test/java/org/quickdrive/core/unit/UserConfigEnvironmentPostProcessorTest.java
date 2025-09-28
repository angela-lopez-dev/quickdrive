package org.quickdrive.core.unit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.quickdrive.core.config.UserConfigEnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;


public class UserConfigEnvironmentPostProcessorTest {
    private final UserConfigEnvironmentPostProcessor userConfigEnvironmentPostProcessor;
    private final SpringApplication application;


    public UserConfigEnvironmentPostProcessorTest() {
        this.userConfigEnvironmentPostProcessor = new UserConfigEnvironmentPostProcessor();
        this.application = Mockito.mock(SpringApplication.class);

    }

    @Test
    public void WhenExternalDatabaseIsSpecifiedThenItIsSetInProcessedEnvironment() {
        ConfigurableEnvironment environment = new MockEnvironment().withProperty("quickdrive.config.file", "user_config_environment_post_processor/with_external_database.yaml");

        userConfigEnvironmentPostProcessor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgres://localhost:5432/postgres");
        assertThat(environment.getProperty("spring.jpa.database-platform")).isEqualTo("");
        assertThat(environment.getProperty("spring.datasource.driver-class-name")).isEqualTo("org.postgresql.Driver");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("postgres");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("postgres");
    }


}
