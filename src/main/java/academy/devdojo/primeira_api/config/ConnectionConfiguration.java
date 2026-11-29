package academy.devdojo.primeira_api.config;

import academy.devdojo.primeira_api.external.dependency.Connection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@Configuration
public class ConnectionConfiguration {
    @Value(value = "${datasource.url}")
    private String url;
    @Value(value = "${datasource.username}")
    private String username;
    @Value(value = "${datasource.password}")
    private String password;

    @Bean
    //@Primary
    @Profile("mysql")
    public Connection connection(){
        return new Connection(url,username,password);
    }
    @Bean
    @Profile({"devcarlos","test"})
    public Connection connectionMySQL(){
        return new Connection(url,username,password);
    }

}
