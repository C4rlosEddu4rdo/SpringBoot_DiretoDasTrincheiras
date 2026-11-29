package academy.devdojo.primeira_api.config;

import academy.devdojo.primeira_api.external.dependency.Connection;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@RequiredArgsConstructor
public class ConnectionConfiguration {
    private final ConnectionConfigurationProperties configProperties;

    @Bean
    //@Primary
    @Profile("mysql")
    public Connection connection() {
        return new Connection(configProperties.url(), configProperties.username(), configProperties.password());
    }

    @Bean
    @Profile({"devcarlos", "test"})
    public Connection connectionMySQL() {
        return new Connection(configProperties.url(), configProperties.username(), configProperties.password());
    }

}
