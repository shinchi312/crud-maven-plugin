package com.argusoft.healthcloud.plugins.helper.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
public class Utils {

    private Utils() {
    }

    public static String toSnakeCase(String input) {
        String[] parts = input.split("(?=[A-Z])");
        return String.join("_", parts).toLowerCase();
    }

    public static void generateDirectories(String outputDir) {
        try {
            Files.createDirectories(Paths.get(outputDir + "/model"));
            Files.createDirectories(Paths.get(outputDir + "/response"));
            Files.createDirectories(Paths.get(outputDir + "/mapper"));
            Files.createDirectories(Paths.get(outputDir + "/controller"));
            Files.createDirectories(Paths.get(outputDir + "/service"));
            Files.createDirectories(Paths.get(outputDir + "/service/impl"));
            Files.createDirectories(Paths.get(outputDir + "/repository"));
            log.info("Created output dir successfully");
        } catch (IOException e) {
            log.error("Failed to create directory: {}", e.getMessage());
        }
    }
}
