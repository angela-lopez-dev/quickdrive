package org.quickdrive.core.integration;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;


@SpringBootTest(properties ={"quickdrive.config.file=database_connectivity/postgres.yaml"})
@Slf4j
public class PosgtreSQLDatabaseConnectivityIT {

     static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:17-alpine")
             .withPassword("test")
             .withUsername("test")
             .withUsername("test")
             .withExposedPorts(5432)
             .withCreateContainerCmdModifier(cmd -> cmd.getHostConfig().withPortBindings(new PortBinding(Ports.Binding.bindPort(5435), new ExposedPort(5432))));

     @BeforeAll
     public static void startContainer() {
         postgreSQLContainer.start();
     }

     @AfterAll
     public static void stopContainer() {
         postgreSQLContainer.stop();
     }


    @Test
    public void whenPostgresExternalDatabaseConfiguredThenOk(){
    }
}
