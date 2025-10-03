package com.argusoft.healthcloud.plugins.helper.dto;


public class Field {
    private String type;
    private String name;
    private String annotations;

    public Field(String type, String name, String annotations) {
        this.type = type;
        this.name = name;
        this.annotations = annotations;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getAnnotations() {
        return annotations;
    }
}