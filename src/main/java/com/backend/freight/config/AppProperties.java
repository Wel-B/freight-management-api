package com.backend.freight.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
		@DefaultValue("./data/uploads") String uploadDir,
		@DefaultValue Admin admin) {

	public record Admin(@DefaultValue("") String email, @DefaultValue("") String password) {
	}
}
