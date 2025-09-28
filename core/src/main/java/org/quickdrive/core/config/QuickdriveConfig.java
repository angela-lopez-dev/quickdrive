package org.quickdrive.core.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuickdriveConfig {

    private DatabaseConfig database;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatabaseConfig {
        private String type;
        private String url;
        private String username;
        private String password;
        private String schema;
    }
}
