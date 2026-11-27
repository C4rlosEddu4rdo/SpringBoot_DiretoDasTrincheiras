package academy.devdojo.primeira_api.commons;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class FileUtils {
    @Autowired
    private ResourceLoader resourceLoader;

    public String readRosourceFile(String file) throws IOException {
        var fileName = resourceLoader.getResource("classpath:%s".formatted(file));
        //return new String(Files.readAllBytes(fileName.toPath()))
        try (var inputStream = fileName.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
