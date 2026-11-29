package academy.devdojo.primeira_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "datasource")
public record ConnectionConfigurationProperties(String url, String username, String password) {
}
