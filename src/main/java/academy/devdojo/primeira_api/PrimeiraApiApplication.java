package academy.devdojo.primeira_api;

import academy.devdojo.primeira_api.config.ConnectionConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ConnectionConfigurationProperties.class)
public class PrimeiraApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrimeiraApiApplication.class, args);
    }

}
