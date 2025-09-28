package org.quickdrive.core.integration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;


@SpringBootTest(properties ={"quickdrive.config.file=database_connectivity/fallback_database.yaml", "spring.datasource.url=jdbc:sqlite:src/test/resources/db/quickdrive.db"})
public class FallbackDatabaseConnectivityIT {

    @AfterAll
    public static void deleteDatabase(){
        File tempDb = new File("src/test/resources/db/quickdrive.db");
        tempDb.delete();
    }

    @Test
    public void whenNoExternalDatabaseConfiguredThenOk(){

    }
}
