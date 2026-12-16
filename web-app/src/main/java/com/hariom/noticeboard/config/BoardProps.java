package com.hariom.noticeboard.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
/** Makes the product organisation-neutral: names come from configuration, not code. */
@ConfigurationProperties(prefix = "board")
public record BoardProps(String name, String tagline, String groupLabel) {}
