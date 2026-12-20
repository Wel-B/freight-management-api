package com.cursobackend.aula6.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @DefaultValue("http://localhost:8080") String baseUrl,
        @DefaultValue("244958994726") String whatsappNumber,
        @DefaultValue("frete@softgapx.com") String contactEmail,
        @DefaultValue("./data/uploads") String uploadDir,
        @DefaultValue("1") String assetVersion,
        @DefaultValue("") String web3formsAccessKey,
        @DefaultValue Admin admin) {

    public record Admin(@DefaultValue("") String email, @DefaultValue("") String password) {
    }

    // URL base sem barra final
    public String base() {
        String b = baseUrl == null ? "" : baseUrl.trim();
        return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
    }
}