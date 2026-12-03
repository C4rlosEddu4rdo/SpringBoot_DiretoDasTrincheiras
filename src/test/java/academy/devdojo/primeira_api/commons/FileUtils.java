package academy.devdojo.primeira_api.commons;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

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

    public String readFile(String file) throws IOException {
        File getFile = resourceLoader.getResource("classpath:%s".formatted(file)).getFile();
        return new String(Files.readAllBytes(getFile.toPath()));
    }
}
