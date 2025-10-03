package com.argusoft.healthcloud.plugins.helper.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class EntityConfig implements Serializable {

    private String entityName;
    private List<FieldConfig> fields;
    private boolean generateFlyWay;
    private FlywayConfig flywayConfig;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class FieldConfig {
        private String name;
        private String packageName;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class FlywayConfig {
        private String name;
        private String dbName;
    }
}

