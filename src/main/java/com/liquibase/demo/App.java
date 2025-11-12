package com.liquibase.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.StringUtils;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        logger.info("Starting Liquibase Blacksmith Testing Application");

        String message = getMessage();
        System.out.println(message);

        ImmutableList<String> features = ImmutableList.of(
            "Sticky Disk Caching",
            "Maven Dependency Management",
            "Fast Build Times"
        );

        logger.info("Blacksmith Features:");
        features.forEach(feature -> logger.info("  - {}", feature));

        logger.info("Application completed successfully");
    }

    public static String getMessage() {
        String baseMessage = "Hello from Liquibase Blacksmith Testing!";
        return StringUtils.capitalize(baseMessage);
    }
}
